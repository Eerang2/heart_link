package heart_link.application.purge;

import heart_link.application.feedback.repository.FeedbackRepository;
import heart_link.application.notice.repository.NoticeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PurgeService {
    private static final int BATCH_SIZE = 500;

    private final NoticeRepository noticeRepository;
    private final FeedbackRepository feedbackRepository;

    @Transactional
    public int purgeNotices(LocalDateTime threshold) {
        int total = 0;
        while (true) {
            Page<Long> page = noticeRepository.findIdsToPurge(threshold, PageRequest.of(0, BATCH_SIZE));
            if (page.isEmpty()) break;
            noticeRepository.deleteAllByIdInBatch(page.getContent());
            total += page.getNumberOfElements();
            // 트랜잭션을 너무 오래 잡지 않게 끊고 싶다면 여기서 메서드를 재호출 or REQUIRES_NEW 사용
        }
        return total;
    }

    @Transactional
    public int purgeFeedbacks(LocalDateTime threshold) {
        int total = 0;
        while (true) {
            Page<Long> page = feedbackRepository.findIdsToPurge(threshold, PageRequest.of(0, BATCH_SIZE));
            if (page.isEmpty()) break;
            feedbackRepository.deleteAllByIdInBatch(page.getContent());
            total += page.getNumberOfElements();
        }
        return total;
    }
}

