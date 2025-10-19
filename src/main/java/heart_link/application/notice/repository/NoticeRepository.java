package heart_link.application.notice.repository;

import heart_link.application.notice.enums.Status;
import heart_link.application.notice.repository.entity.NoticeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NoticeRepository extends JpaRepository<NoticeEntity, Long> {
    List<NoticeEntity> findByStatus(Status status);

    @Query("""
                select n.id from NoticeEntity n
                where n.status = heart_link.application.notice.enums.Status.INACTIVE
                  and n.deletedAt < :threshold
                order by n.id asc
            """)
    Page<Long> findIdsToPurge(@Param("threshold") LocalDateTime threshold, Pageable pageable);
}

