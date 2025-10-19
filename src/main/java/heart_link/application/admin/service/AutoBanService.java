package heart_link.application.admin.service;

import heart_link.application.member.enums.MemberStatus;
import heart_link.application.member.repository.MemberRepository;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.report.enums.ReportStatus;
import heart_link.application.report.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AutoBanService {

    private static final int AUTO_BAN_THRESHOLD = 5;

    private final ReportRepository reportRepository;
    private final MemberRepository memberRepository;
    private final AdminMemberService adminMemberService; // 기존 ban 로직(블랙리스트/히스토리 등) 재사용

    @Transactional
    public void autoBanIfOverThreshold(Long targetMemberId) {
        long accepted = reportRepository.countByTargetIdAndStatus(targetMemberId, ReportStatus.ACCEPTED);
        if (accepted < AUTO_BAN_THRESHOLD) return;

        // 동시성 대비: 멤버 잠금 후 상태 확인
        MemberEntity m = memberRepository.findByIdForUpdate(targetMemberId) // 아래 @Lock 메서드 추가 예시
                .orElseThrow(() -> new IllegalArgumentException("member not found: " + targetMemberId));

        if (m.getStatus() == MemberStatus.BANNED) return; // 이미 차단이면 무시

        String reason = "자동 차단: 신고 수락 누적 " + accepted + "회";
        // 관리자가 아니라 시스템 차단이면 adminId=null 또는 전용 SYSTEM_ADMIN_ID 사용
        adminMemberService.banMember(null, targetMemberId, reason, null);
    }
}
