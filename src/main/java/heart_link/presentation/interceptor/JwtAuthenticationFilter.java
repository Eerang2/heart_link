package heart_link.presentation.interceptor;

import heart_link.infrastructure.provider.JwtProvider;
import heart_link.infrastructure.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final JwtUtil jwtUtil;

    private static final AntPathMatcher matcher = new AntPathMatcher();

    // 공개(permitAll) 경로들 - 보안설정과 반드시 일치시켜 주세요
    private static final List<String> PERMIT_ALL = List.of(
            "/", "/index.html", "/favicon.ico",
            "/static/**", "/assets/**",
            "/health",
            "/notices/**",
            "/feedback/**",
            "/ws/**",
            "/naver/**",
            "/image/**",
            "/api/on/auth/refresh",
            "/admin/login", "/admin/logout", "/admin/check", "/naver/**"
    );

    public JwtAuthenticationFilter(JwtProvider jwtProvider, JwtUtil jwtUtil) {
        this.jwtProvider = jwtProvider;
        this.jwtUtil = jwtUtil;
    }

    private boolean isPermitAll(HttpServletRequest req) {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) return true;
        String uri = req.getRequestURI();
        for (String p : PERMIT_ALL) {
            if (matcher.match(p, uri)) return true;
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            // 공개 경로는 무조건 통과(원하면 유효 토큰만 세팅)
            if (isPermitAll(request)) {
                String token = jwtProvider.resolveToken(request);
                if (token != null && jwtProvider.validateToken(token)) {
                    Claims claims = jwtUtil.extractAllClaims(token);
                    Authentication auth = (claims.get("role", String.class) != null)
                            ? jwtProvider.getAdminAuthentication(token)
                            : jwtProvider.getAuthentication(token);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
                chain.doFilter(request, response);
                return;
            }

            // 보호 경로
            String token = jwtProvider.resolveToken(request);
            if (token != null && jwtProvider.validateToken(token)) {
                Claims claims = jwtUtil.extractAllClaims(token);
                Authentication auth = (claims.get("role", String.class) != null)
                        ? jwtProvider.getAdminAuthentication(token)
                        : jwtProvider.getAuthentication(token);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } else {
                // ❗ 중요한 부분: 여기서 401을 쓰지 말고 컨텍스트만 비움
                SecurityContextHolder.clearContext();
            }

            chain.doFilter(request, response);
        } catch (Exception ex) {
            // 예외가 나도 API를 막지 말고 컨텍스트 비우고 흘려보내면
            // 보호 경로에서는 AuthenticationEntryPoint가 401을 리턴함
            SecurityContextHolder.clearContext();
            chain.doFilter(request, response);
        }
    }
}
