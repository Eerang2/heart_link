package heart_link.application.admin.service;

import heart_link.application.member.repository.MemberRepository;
import heart_link.application.member.repository.entity.MemberBanHistoryEntity;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.impl.MemberBanHistoryRepository;
import heart_link.application.report.repository.ReportRepository;
import heart_link.presentation.admin.data.response.AdminMemberResponse;
import heart_link.presentation.admin.data.response.AdminUserItem;
import heart_link.presentation.admin.data.response.BanHistoryResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminMemberService {

    private final MemberRepository memberRepository;
    private final MemberBanHistoryRepository banHistoryRepository;
    private final ReportRepository reportRepository;

    @Transactional
    public Page<AdminMemberResponse> getMemberList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return memberRepository.findAll(pageable)
                .map(AdminMemberResponse::from);
    }
    @Transactional
    public void banMember(Long memberKey, Long adminId, String reason,LocalDateTime until) {
        MemberEntity member = memberRepository.findById(memberKey)
                .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다. id=" + memberKey));
        member.ban();
        banHistoryRepository.save(MemberBanHistoryEntity.ban(memberKey,adminId, reason, until));
    }
    @Transactional
    public void unbanMember(Long memberKey, Long adminId) {

        MemberEntity member = memberRepository.findById(memberKey)
                .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다. id=" + memberKey));

        member.unban();
        banHistoryRepository.save(MemberBanHistoryEntity.unban(memberKey, adminId));

    }

    public List<BanHistoryResponse> getBanHistory(Long memberId) {
        return banHistoryRepository.findByMemberKeyOrderByIdDesc(memberId).stream()
                .map(BanHistoryResponse::from)
                .toList();
    }


    public Page<AdminUserItem> listUsers(Pageable pageable) {
        Page<MemberEntity> page = memberRepository.findAll(pageable);
        List<MemberEntity> users = page.getContent();
        if (users.isEmpty()) return page.map(m -> AdminUserItem.of(m, 0, 0));

        List<Long> ids = users.stream().map(MemberEntity::getId).toList();

        Map<Long, long[]> map = new HashMap<>();
        for (var row : reportRepository.countAcceptedAndPendingByMemberIds(ids)) {
            map.put(row.getMemberId(), new long[]{row.getAcc() == null ? 0 : row.getAcc(),
                    row.getPend() == null ? 0 : row.getPend()});
        }

        return page.map(m -> {
            long[] v = map.getOrDefault(m.getId(), new long[]{0, 0});
            return AdminUserItem.of(m, v[0], v[1]);
        });
    }
}
