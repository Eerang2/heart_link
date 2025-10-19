package heart_link.application.member.repository;

import heart_link.application.member.repository.entity.HeartEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HeartRepository extends JpaRepository<HeartEntity, Long> {
    Optional<HeartEntity> findByMemberIdAndTargetId(Long memberId, Long targetId);

    List<HeartEntity> findAllByMemberId(Long memberId);
}
