package heart_link.application.member.repository;

import heart_link.application.member.repository.entity.BlackListEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlackListRepository extends JpaRepository<BlackListEntity, Long> {

    // refreshToken 으로 존재여부 확인
    Boolean existsByRefreshTokenId(Long blackListTokenId);

    // accessToken 으로 존재여부 확인
    Boolean existsByValue(String value);
}
