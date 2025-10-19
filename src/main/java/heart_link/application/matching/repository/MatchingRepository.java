package heart_link.application.matching.repository;

import heart_link.application.matching.enums.MatchStatus;
import heart_link.application.matching.repository.entity.MatchingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MatchingRepository extends JpaRepository<MatchingEntity, Long> {
    Boolean existsByCurrentIdAndTargetId(Long currentId, Long targetId);

    // 내가 보낸 요청 중 PENDING/ACCEPTED 대상(다시 보여주지 않기)
    @Query("""
                select m.targetId
                from MatchingEntity m
                where m.currentId = :currentId
                  and m.matchingStatus in :statuses
            """)
    List<Long> findTargetsICurrentlyRequestedWithStatuses(
            @Param("currentId") Long currentId,
            @Param("statuses") List<MatchStatus> statuses
    );

    // 상대가 나에게 보낸 요청(알고리즘 정책에 따라 제외할지 선택): PENDING/ACCEPTED
    @Query("""
                select m.currentId
                from MatchingEntity m
                where m.targetId = :me
                  and m.matchingStatus in :statuses
            """)
    List<Long> findUsersRequestedMeWithStatuses(
            @Param("me") Long me,
            @Param("statuses") List<MatchStatus> statuses
    );
}
