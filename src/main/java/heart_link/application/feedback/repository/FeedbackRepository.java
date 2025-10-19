package heart_link.application.feedback.repository;

import heart_link.application.feedback.repository.entity.FeedbackEntity;
import heart_link.application.notice.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<FeedbackEntity, Long> {
    List<FeedbackEntity> findByStatus(Status status);

    List<FeedbackEntity> findAllByMemberKeyAndStatus(Long memberKey, Status status);

    @Query("""
                select f.id from FeedbackEntity f
                where f.status = heart_link.application.notice.enums.Status.INACTIVE
                  and f.deletedAt < :threshold
                order by f.id asc
            """)
    Page<Long> findIdsToPurge(@Param("threshold") LocalDateTime threshold, Pageable pageable);
}

