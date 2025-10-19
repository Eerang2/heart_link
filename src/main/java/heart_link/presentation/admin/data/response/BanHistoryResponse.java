package heart_link.presentation.admin.data.response;


import heart_link.application.member.repository.entity.MemberBanHistoryEntity;

import java.time.LocalDateTime;

public record BanHistoryResponse(
        Long id,
        String action,              // "BAN" | "UNBAN"
        String reason,
        LocalDateTime createdAt,    // 기록 시각
        LocalDateTime until,        // 임시 밴 만료 (없으면 null)
        Long adminId,
        String adminName            // 없으면 null
) {
    public static BanHistoryResponse from(MemberBanHistoryEntity mb) {
        return new BanHistoryResponse(
                mb.getId(),
                mb.getAction().name(),
                mb.getReason(),
                mb.getCreatedAt(),
                mb.getUntil(),
                mb.getAdminId(),
                null // 엔티티에 adminName이 있으면 mb.getAdminName() 으로 교체
        );
    }
}