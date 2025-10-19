package heart_link.infrastructure.provider;

import heart_link.application.admin.repository.entity.AdminEntity;
import heart_link.application.member.repository.RefreshTokenRepository;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.entity.RefreshTokenEntity;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.infrastructure.util.data.JwtPayloadResponseDTO;
import heart_link.infrastructure.util.data.TokensResponseDTO;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtProvider {

    private final RefreshTokenRepository refreshTokenRepository;

    private final JwtUtil jwtUtil;


    public TokensResponseDTO generateToken(MemberEntity memberEntity) {
        // 이전 리프레시 토큰 존재 시 삭제
        refreshTokenRepository.findByMemberId(memberEntity.getId())
                .ifPresent(refreshTokenRepository::delete);

        String accessToken = jwtUtil.generateAccessToken(JwtPayloadResponseDTO.of(memberEntity));
        String refreshToken = jwtUtil.generateRefreshToken(memberEntity.getId());

        RefreshTokenEntity newToken = RefreshTokenEntity.of(memberEntity.getId(), refreshToken);
        refreshTokenRepository.save(newToken);

        return new TokensResponseDTO(accessToken, refreshToken);
    }

    public String resolveToken(HttpServletRequest request) {
        return jwtUtil.extractAccessToken(request);
    }

    public boolean validateToken(String token) {
        return jwtUtil.isValid(token);
    }

    public Authentication getAuthentication(String token) {
        String userId = jwtUtil.getSubject(token);
        return new UsernamePasswordAuthenticationToken(userId, null, null);
    }

    public String generateAdminToken(AdminEntity adminEntity) {
        return jwtUtil.generateAdminAccessToken(adminEntity.getId(),adminEntity.getRole());
    }

    public Authentication getAdminAuthentication(String token) {
        Claims claims = jwtUtil.extractAllClaims(token);
        String role = claims.get("role", String.class); // 예: "ADMIN" or "MANAGER"

        // ROLE_ 접두어 필수
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));

        return new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities);
    }

    public String getAdminRole(String token) {
        try {
            Claims claims = jwtUtil.extractAllClaims(token);
            return claims.get("role", String.class);
        } catch (Exception e) {
            return null;
        }
    }

}
