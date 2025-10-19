package heart_link.presentation.member.auth;

import heart_link.application.member.enums.MemberStatus;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.service.AuthService;
import heart_link.application.member.service.NaverAuthService;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.presentation.member.data.response.MemberProviderResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class SocialLoginController {

    private final NaverAuthService naverAuthService;
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    /**
     * 네이버 본인 인증 API
     * @return 회원가입 리다이렉트
     */
    @GetMapping("/naver/callback")
    public ResponseEntity<?> naverCallback(@RequestParam("code") String code,
                                @RequestParam("state") String state,
                                           HttpSession session
    ) throws Exception {

        MemberProviderResponse provider = naverAuthService.authenticate(code, state, session);

        Optional<MemberEntity> memberOpt = authService.findByEmail(provider.getEmail());

        // 신규(미가입) 사용자에게만 임시가입 토큰 생성
        // (기존 유저면 쓸 일이 없으니 굳이 만들 필요 없음)
        if (memberOpt.isEmpty()) {
            String token = jwtUtil.generateTemporarySignupToken(provider);
            return ResponseEntity.ok(Map.of(
                    "status", "AGREEMENT",
                    "token", token
            ));
        }

        MemberEntity m = memberOpt.get();

        // ✅ 차단 상태면 바로 403
        if (m.getStatus() == MemberStatus.BANNED) {
            return ResponseEntity.status(403).body(Map.of(
                    "status", "BANNED",
                    "message", "차단된 계정입니다. 문의해주세요."
            ));
        }

        // 정상 로그인 OK
        return ResponseEntity.ok(Map.of(
                "status", "LOGIN",
                "id", m.getId()
        ));
    }
}
