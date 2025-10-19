package heart_link.application.mypage.repository;

import heart_link.application.mypage.repository.entity.MatchingSettingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MatchingSettingRepository extends JpaRepository<MatchingSettingEntity, Long> {

    // MatchingSettingEntity findByMemberId(Long memberId);

    Optional<MatchingSettingEntity> findByMemberId(Long memberId);
}
