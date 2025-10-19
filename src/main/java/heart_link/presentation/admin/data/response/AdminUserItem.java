package heart_link.presentation.admin.data.response;

import heart_link.application.member.repository.entity.MemberEntity;

public record AdminUserItem(
        Long id, String name, String email, String gender, Integer age,
        String providerType, long reportAcceptedCount,   // 수락 누적
        long reportPendingCount     // 미확인(대기)
) {
    public static AdminUserItem of(MemberEntity m, long acc, long pend) {
        return new AdminUserItem(
                m.getId(), m.getName(), m.getEmail(),
                m.getGender() != null ? m.getGender().name() : null,
                m.getAge(),
                m.getProviderType() != null ? m.getProviderType().name() : null,
                acc, pend
        );
    }
}
