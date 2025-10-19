package heart_link.presentation.member.api;

import heart_link.application.exceptions.enums.ErrorCode;
import heart_link.application.exceptions.jwt.UnauthorizedAccessException;
import heart_link.application.files.FileUpload;
import heart_link.application.member.repository.entity.HeartEntity;
import heart_link.application.member.repository.entity.ProfileImageEntity;
import heart_link.application.member.service.AuthService;
import heart_link.application.member.service.HeartService;
import heart_link.infrastructure.util.CookieUtil;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.infrastructure.util.data.TokensResponseDTO;
import heart_link.presentation.member.data.AuthConstants;
import heart_link.presentation.member.data.request.MemberSignUpRequest;
import heart_link.presentation.member.data.request.OAuthStateRequest;
import heart_link.presentation.member.data.response.ProfileResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class MemberRestController {

    private final AuthService authService;
    private final FileUpload<ProfileImageEntity> fileUpload;
    private final JwtUtil jwtUtil;
    private final CookieUtil cookieUtil;
    private final HeartService heartService;

    /*
        회원가입
     */
    @PostMapping("/member/profile")
    public ResponseEntity<Long> signup(@RequestPart("data") @Valid MemberSignUpRequest member,
                                       @RequestPart("images") List<MultipartFile> images
    ) {
        List<ProfileImageEntity> imageUrls = fileUpload.upload(images);
        Long id = authService.signup(imageUrls, member).getId();

        return ResponseEntity.ok(id);
    }


    /*
        sessionStorage 에 네이버 인증 정보 저장

        - 네이버 인증 시 네이버인증 된 key 저장
        - 회원가입 제한시간을 위해 네이버 인증된 이후 시간 저장
     */
    @PostMapping("/setOauthState")
    public String setOauthState(@RequestBody OAuthStateRequest request, HttpSession session) {
        // 클라이언트에서 전달한 oauth_state 값을 세션에 저장
        session.setAttribute("oauth_state", request.getOauthState());
        session.setAttribute("oauth_state_created_at", System.currentTimeMillis());

        return "세션 저장";
    }

    /*
        sessionStorage 에 약관동의 인증 정보 저장
     */
    @PostMapping("/agreements")
    public void agreement(@RequestBody Map<String, Boolean> agreements, HttpSession session) {
        session.setAttribute("agreements", agreements);
    }

    @GetMapping("/on/profile/modal/{memberId}")
    public ResponseEntity<ProfileResponse> profileModal(@PathVariable("memberId") Long memberId) {
        ProfileResponse modalProfile = authService.getModalProfile(memberId);
        return ResponseEntity.ok(modalProfile);
    }


    /*
        로그아웃
     */
    @PostMapping("/logout")
    public void logout(HttpServletRequest request, HttpServletResponse response) {

        TokensResponseDTO tokensDTO = extractTokens(request);
        Long memberId = jwtUtil.extractMemberId(tokensDTO.getAccessToken());

        authService.logout(tokensDTO, memberId);

        // 클라이언트 쿠키 만료 처리
        cookieUtil.deleteRefreshToken(response);
    }

    /*
        리프레시 토큰
        - 만료된 엑세스 토큰을 리프레시토큰으로 재발급
        - 재발급 시 엑세스, 리프레시 토큰 둘 다 재발급
     */
    @PostMapping("/on/auth/refresh")
    public ResponseEntity<Map<String, String>> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        // 쿠키에서 refreshToken 추출
        String refreshToken = cookieUtil.extractRefreshTokenFromCookie(request);

        // 새 access/refresh token 발급
        TokensResponseDTO tokenRes = authService.generateNewToken(refreshToken);
        saveTokens(response, tokenRes);

        Map<String, String> body = new HashMap<>();
        body.put("accessToken", tokenRes.getAccessToken());

        return ResponseEntity.ok(body);
    }


    // 헤더 읽고 토큰 추출
    private TokensResponseDTO extractTokens(HttpServletRequest request) {
        String accessToken = request.getHeader(AuthConstants.HEADER_AUTHORIZATION);

        // Authorization 헤더가 없거나 Bearer로 시작하지 않으면 예외 처리
        if (accessToken == null || !accessToken.startsWith(AuthConstants.TOKEN_PREFIX)) {
            throw new UnauthorizedAccessException(ErrorCode.UNAUTHORIZED_ACCESS);
        }

        // Bearer 앞부분 제거
        accessToken = accessToken.replace(AuthConstants.TOKEN_PREFIX, "");

        String refreshToken = cookieUtil.extractRefreshTokenFromCookie(request);
        return new TokensResponseDTO(accessToken, refreshToken);
    }

    private void saveTokens(HttpServletResponse response, TokensResponseDTO tokenRes) {
        // http 쿠키 저장
        cookieUtil.addRefreshTokenToCookie(tokenRes.getRefreshToken(), response);
        response.setHeader(AuthConstants.HEADER_AUTHORIZATION, AuthConstants.TOKEN_PREFIX + tokenRes.getAccessToken());
    }

    @PutMapping("/on/heart/{targetId}")
    public ResponseEntity<Void> heartMember(@PathVariable("targetId") Long targetId, HttpServletRequest request) {
        Long memberId = jwtUtil.getMemberId(request);
        heartService.heartMember(HeartEntity.of(memberId, targetId));
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/on/heart/{targetId}")
    public ResponseEntity<Void> unHeartMember(@PathVariable("targetId") Long targetId, HttpServletRequest request) {
        Long memberId = jwtUtil.getMemberId(request);
        heartService.unHeartMember(HeartEntity.of(memberId, targetId));
        return ResponseEntity.ok().build();
    }


}
