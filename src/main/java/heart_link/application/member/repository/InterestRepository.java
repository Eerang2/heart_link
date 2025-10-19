package heart_link.application.member.repository;

import heart_link.application.member.repository.entity.InterestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterestRepository extends JpaRepository<InterestEntity, Long> {

    List<InterestEntity> findByMemberId(Long memberId);

    void deleteByMemberId(Long memberId);
}
