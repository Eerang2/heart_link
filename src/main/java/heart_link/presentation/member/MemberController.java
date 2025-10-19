package heart_link.presentation.member;

import heart_link.application.exceptions.enums.ErrorCode;
import heart_link.application.exceptions.jwt.ExpiredAccessTokenException;
import heart_link.application.member.enums.ProviderType;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.service.AuthService;
import heart_link.infrastructure.provider.JwtProvider;
import heart_link.infrastructure.util.CookieUtil;
import heart_link.infrastructure.util.data.TokensResponseDTO;
import heart_link.presentation.member.data.AuthConstants;
import heart_link.presentation.member.data.response.MemberProviderResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
public class MemberController {
    private final JwtProvider jwtProvider;
    private final AuthService authService;
    private final CookieUtil cookieUtil;

    /*
        로그인
     */
    @PostMapping("/login/{memberId}")
    public ResponseEntity<Map<String, String>> login(@PathVariable Long memberId,
                                                     HttpServletResponse response
    ) {
        MemberEntity memberEntity = authService.findById(memberId)
                .orElseThrow(IllegalArgumentException::new);

        TokensResponseDTO tokensResponseDTO = jwtProvider.generateToken(memberEntity);
        saveTokens(response, tokensResponseDTO);
        Map<String, String> body = new HashMap<>();
        body.put("accessToken", tokensResponseDTO.getAccessToken());

        return ResponseEntity.ok(body);
    }

    /*
        회원가입 시 네이버에서 추출한 유저 정보 담음
     */
    @GetMapping("/api/member/session-info")
    public ResponseEntity<?> getSessionInfo(HttpSession session) {
        MemberProviderResponse member = (MemberProviderResponse) session.getAttribute("member");
        ProviderType providerType = (ProviderType) session.getAttribute("providerType");

        if (member == null || providerType == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("세션 정보가 없습니다.");
        }

        return ResponseEntity.ok(Map.of(
                "name", member.getName(),
                "email", member.getEmail(),
                "gender", member.getGender(),
                "providerType", providerType.name()
        ));
    }

    // 헤더에 엑세스 토큰 존재 확인을 위한 임시 메소드
    @GetMapping("/api/on/ping")
    public ResponseEntity<String> ping(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ExpiredAccessTokenException(ErrorCode.EXPIRED_TOKEN);
        }
        log.info("💡 Authorization: {}", authHeader);
        return ResponseEntity.ok("pong");
    }

    private void saveTokens(HttpServletResponse response, TokensResponseDTO tokenRes) {
        // http 쿠키 저장
        cookieUtil.addRefreshTokenToCookie(tokenRes.getRefreshToken(), response);
        response.setHeader(AuthConstants.HEADER_AUTHORIZATION, AuthConstants.TOKEN_PREFIX + tokenRes.getAccessToken());
    }
}
