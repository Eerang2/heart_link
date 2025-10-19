package heart_link.application.member.repository.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "member_ban_history")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberBanHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 대상 회원
    @Column(nullable = false)
    private Long memberKey;

    // 조치한 관리자 (필요 없다면 nullable로)
    @Column(nullable = false)
    private Long adminId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Action action; // BAN or UNBAN

    @Column(length = 200)
    private String reason;

    // 임시 밴 만료 시각(영구 밴이면 null)
    private LocalDateTime until;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum Action { BAN, UNBAN }

    public static MemberBanHistoryEntity ban(Long memberKey, Long adminId, String reason, LocalDateTime until) {
        return MemberBanHistoryEntity.builder()
                .memberKey(memberKey)
                .adminId(adminId)
                .action(Action.BAN)
                .reason(reason)
                .until(until)
                .build();
    }

    public static MemberBanHistoryEntity unban(Long memberKey, Long adminId) {
        return MemberBanHistoryEntity.builder()
                .memberKey(memberKey)
                .adminId(adminId)
                .action(Action.UNBAN)
                .build();
    }
}
