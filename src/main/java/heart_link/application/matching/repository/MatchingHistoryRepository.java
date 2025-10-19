package heart_link.application.matching.repository;

import heart_link.application.matching.repository.entity.MatchingHistoryEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 매칭 히스토리 repository
 */
public interface MatchingHistoryRepository extends JpaRepository<MatchingHistoryEntity, Long> {

    @Query("SELECT h FROM MatchingHistoryEntity h WHERE h.currentId = :userId")
    List<MatchingHistoryEntity> findByRequesterId(@Param("userId") Long userId);

    // 최근 기간 + 최신순 상한으로 제외 리스트 생성 (현재 네 엔티티 필드명 currentId/matchedId에 맞춤)
    @Query("""
                select h.matchedId
                from MatchingHistoryEntity h
                where h.currentId = :currentId
                  and h.matchedAt >= :cutoff
                order by h.matchedAt desc
            """)
    List<Long> findRecentMatchedIds(
            @Param("currentId") Long currentId,
            @Param("cutoff") LocalDateTime cutoff,
            Pageable pageable
    );
}
