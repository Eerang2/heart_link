package heart_link.application.member.service;

import heart_link.application.member.repository.BlackListRepository;
import heart_link.application.member.repository.RefreshTokenRepository;
import heart_link.application.member.repository.entity.BlackListEntity;
import heart_link.application.member.repository.entity.RefreshTokenEntity;
import heart_link.infrastructure.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtUtil jwtUtil;
    private final BlackListRepository blackListRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public void addToBlacklist(RefreshTokenEntity refreshTokenEntity, String accessToken) {
        // 블랙리스트에 해당 엑세스 토큰이 존재하는지 체크
        if (!blackListRepository.existsByValue(accessToken)) {
            // jwt 에서 엑세스 토큰 만료일 추출
            LocalDateTime expiredAt = jwtUtil.extractExpiration(accessToken); // 토큰에서 만료일 추출
            BlackListEntity blackListTokenEntity = BlackListEntity
                    .of(refreshTokenEntity, accessToken, expiredAt);

            // 블랙리스트 저장
            blackListRepository.save(blackListTokenEntity);
        }

    }
}
