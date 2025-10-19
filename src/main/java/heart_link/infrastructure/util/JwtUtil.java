package heart_link.infrastructure.util;


import heart_link.application.admin.enums.AdminRole;
import heart_link.application.exceptions.enums.ErrorCode;
import heart_link.application.exceptions.jwt.InvalidJwtPayloadException;
import heart_link.application.member.enums.Gender;
import heart_link.infrastructure.util.data.JwtPayloadResponseDTO;
import heart_link.infrastructure.util.data.JwtProperties;
import heart_link.presentation.member.data.AuthConstants;
import heart_link.presentation.member.data.response.MemberProviderResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * jwt 관련 util 클래스
 *
 * @author 이진우
 * @since 2025.4.23
 * <p>
 * - jwt시크릿 키와 만료기간 properties 생성자 생성
 */
@Component
@Slf4j
public class JwtUtil {

    private final String secretKeyString;
    private final JwtProperties jwtProperties;

    public JwtUtil(@Value("${jwt.secret}") String secretKeyString, JwtProperties jwtProperties) {
        this.secretKeyString = secretKeyString;
        this.jwtProperties = jwtProperties;
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKeyString.getBytes());
    }

    // 액세스 토큰 생성
    public String generateAccessToken(JwtPayloadResponseDTO payload) {
        if (payload.getMemberId() == null || payload.getGender() == null) {
            throw new InvalidJwtPayloadException(ErrorCode.INVALID_REQUEST_BODY);
        }

        return Jwts.builder()
                .setSubject(payload.getMemberId().toString())
                .claim("gender", payload.getGender().name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getAccessTokenExpireTime()))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // 리프레시 토큰 생성
    public String generateRefreshToken(Long memberId) {
        return Jwts.builder()
                .setSubject(memberId.toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getRefreshTokenExpireTime()))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // 토큰 생성
    public String generateTemporarySignupToken(MemberProviderResponse member) {
        return Jwts.builder()
                .setSubject("temp-signup")
                .claim("email", member.getEmail())
                .claim("name", member.getName())
                .claim("age", member.getAge())
                .claim("birthday", member.getBirthday())
                .claim("gender", member.getGender())
                .claim("providerType", member.getProviderType())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 10 * 60 * 1000)) // 10분
                .signWith(getSigningKey())
                .compact();
    }

    // 토큰 추출
    public String extractAccessToken(HttpServletRequest request) {
        String bearer = request.getHeader(AuthConstants.HEADER_AUTHORIZATION);
        if (bearer != null && bearer.startsWith(AuthConstants.TOKEN_PREFIX)) {
            return bearer.substring(7);
        }

        // 2. 쿠키에서 accessToken 찾기
        else if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("accessToken".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }

    // 토큰 유효성 검사
    public boolean validateAccessToken(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Access token invalid: {}", e.getMessage());
            return false;
        }
    }

    public boolean validateRefreshToken(String refreshToken) {
        try {
            extractAllClaims(refreshToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Claims 추출  // ES 퍼블릭으로 해줬음
    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // subject 추출
    public String getSubject(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Long extractMemberId(String token) {
        return Long.valueOf(getSubject(token));
    }

    // 만료일 추출
    public LocalDateTime extractExpiration(String token) {
        return LocalDateTime.ofInstant(
                extractAllClaims(token).getExpiration().toInstant(),
                ZoneId.systemDefault()
        );
    }

    // accessToken → DTO 변환
    public JwtPayloadResponseDTO extractPayloadDTO(String accessToken) {
        Claims claims = extractAllClaims(accessToken);
        return JwtPayloadResponseDTO.builder()
                .memberId(Long.valueOf(claims.getSubject()))
                .gender(Gender.valueOf(claims.get("gender", String.class)))
                .build();
    }

    // 만료된 토큰에서 gender 추출
    public String extractGenderFromExpiredToken(String token) {
        try {
            return extractAllClaims(token).get("gender", String.class);
        } catch (JwtException e) {
            log.error("Failed to extract gender from token", e);
            return null;
        }
    }

    // 유효성 검사용 (호환용 메서드)
    public boolean isValid(String token) {
        return validateAccessToken(token);
    }

    public Long getMemberId(HttpServletRequest request) {
        return extractMemberId(extractAccessToken(request));
    }

    // 관리자용 AccessToken 생성 (role만 넣음)
    public String generateAdminAccessToken(Long adminId, AdminRole role) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + jwtProperties.getAccessTokenExpireTime());

        return Jwts.builder()
                .setSubject(String.valueOf(adminId))           // 표준 claim: sub = adminId
                .claim("aid", adminId)                         // 커스텀 claim: 관리자 id
                .claim("role", role.name())                    // 문자열로 넣는게 안전
                .claim("typ", "ADMIN_ACCESS")                  // 토큰 구분(선택)
                // .setIssuer("ONDA")                           // 발급자(선택)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    public Long extractAdminId(String token) {
        Claims c = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        Object v = c.get("aid");
        if (v instanceof Integer) return ((Integer) v).longValue();
        if (v instanceof Long)    return (Long) v;
        // 혹시 aid가 없으면 sub 사용
        return Long.parseLong(c.getSubject());
    }

}
