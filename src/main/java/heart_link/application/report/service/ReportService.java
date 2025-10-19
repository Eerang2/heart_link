package heart_link.application.report.service;

import heart_link.application.admin.service.AutoBanService;
import heart_link.application.chat.repository.ChatRoomRepository;
import heart_link.application.member.repository.MemberRepository;
import heart_link.application.report.repository.ReportRepository;
import heart_link.application.report.repository.entity.ReportEntity;
import heart_link.presentation.report.data.response.ReportListItem;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final AutoBanService autoBanService;
    private final MemberRepository memberRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final ReportRepository reportRepository;

    @Transactional
    public void createReport(ReportEntity reportEntity, Long memberId) {
        //존재여부 확인
        Set<Long> userIds = new HashSet<>(List.of(reportEntity.getTargetId(), memberId));
        long result = memberRepository.countByIdIn(userIds);
        if (result != userIds.size()) {
            throw new IllegalArgumentException("유저가 없습니다.");
        }

        //채팅방 여부 확인
        chatRoomRepository.findById(reportEntity.getChatroomId())
                .orElseThrow(IllegalArgumentException::new);

        // 신고 접수
        reportRepository.save(ReportEntity.of(reportEntity, memberId));
    }

    public List<ReportEntity> getReports() {
        return reportRepository.findAll();
    }

    public List<ReportListItem> getAllReportByMemberId(Long memberId) {
        return reportRepository.findListWithName(memberId);
    }


    @Transactional
    public ReportListItem accept(Long reportId) {
        ReportEntity r = reportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("신고 없음: " + reportId));
        r.accept();  // ✅ 엔티티에 위임
        // ✅ 수락 후 즉시 자동 차단 체크
        autoBanService.autoBanIfOverThreshold(r.getTargetId());

        return reportRepository.findDetailWithNames(reportId);
    }

    @Transactional
    public ReportListItem reject(Long reportId) {
        ReportEntity r = reportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("신고 없음: " + reportId));
        r.reject();  // ✅ 엔티티에 위임
        return reportRepository.findDetailWithNames(reportId);
    }

}
