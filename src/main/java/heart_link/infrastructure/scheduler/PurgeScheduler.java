package heart_link.infrastructure.scheduler;


import heart_link.application.purge.PurgeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
@RequiredArgsConstructor
@Slf4j
public class PurgeScheduler {

    private final PurgeService purgeService;

    // 매일 새벽 3시 (KST)
    @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Seoul")
    public void purgeDeletedRows() {
        // 하루 전 시각 계산 (KST)
        LocalDateTime threshold = LocalDateTime.now(ZoneId.of("Asia/Seoul")).minusDays(1);

        int noticeCnt = purgeService.purgeNotices(threshold);
        int feedbackCnt = purgeService.purgeFeedbacks(threshold);

        log.info("Purge done. notices={}, feedbacks={}, threshold={}", noticeCnt, feedbackCnt, threshold);
    }
}

