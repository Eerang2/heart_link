package heart_link.presentation.interceptor;

import heart_link.infrastructure.util.CookieUtil;
import heart_link.infrastructure.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

@Component
public class TokenRedirectInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final CookieUtil cookieUtil;

    private static final String START_URL = "/";     // 공개 시작 페이지
    private static final AntPathMatcher matcher = new AntPathMatcher();

    // 공개 페이지(permitAll) – 여기서는 리다이렉트/차단하지 않음
    private static final List<String> PUBLIC_PAGES = List.of(
            "/", "/index.html", "/favicon.ico",
            "/notices/**", "/feedback/**",
            "/naver/**", "/image/**",
            "/admin/login"
    );

    // 보호 페이지 – 리프레시 없거나 무효면 / 로 보냄
    private static final List<String> PROTECTED_PAGES = List.of(
            "/main", "/mypage", "/communityList", "/communityWrite", "/community/edit/**",
            "/chatting", "/random/matching"
    );

    public TokenRedirectInterceptor(JwtUtil jwtUtil, CookieUtil cookieUtil) {
        this.jwtUtil = jwtUtil;
        this.cookieUtil = cookieUtil;
    }

    private boolean matches(List<String> patterns, String uri) {
        for (String p : patterns) {
            if (matcher.match(p, uri)) return true;
        }
        return false;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 여기로 들어오는 건 /api/** 제외된 “페이지 라우팅”이라고 가정
        final String uri = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true; // CORS 프리플라이트

        // 공개 페이지면 무조건 통과
        if (matches(PUBLIC_PAGES, uri)) return true;

        // 보호 페이지라면 “리프레시 쿠키”로만 판단
        String refreshToken = cookieUtil.extractRefreshTokenFromCookie(request);

        boolean refreshValid = refreshToken != null && jwtUtil.validateRefreshToken(refreshToken);

        if (!refreshValid && matches(PROTECTED_PAGES, uri)) {
            // 쿠키 만료(발급과 동일한 name/path/domain/samesite/secure로)
            cookieUtil.deleteRefreshToken(response);

            // 캐시 방지
            response.setHeader("Cache-Control", "no-store");
            response.setHeader("Pragma", "no-cache");

            // 로그인/시작 화면으로
            response.sendRedirect(START_URL + "?reason=expired");
            return false;
        }

        // 리프레시가 유효하거나 보호 페이지가 아니면 통과
        // (액세스 토큰은 프론트 axios가 /api/on/auth/refresh로 갱신)
        return true;
    }
}
