package heart_link.application.mypage.repository.entity;

import heart_link.application.member.repository.entity.MemberEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "MATCHING_SETTINGS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class MatchingSettingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "matching_setting_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false, unique = true)
    private MemberEntity member;

    @Column(name = "romance_matting", nullable = false)
    private boolean romanceMatching;

    @Column(name = "friend_matting", nullable = false)
    private boolean friendMatching;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public static MatchingSettingEntity of(MemberEntity member, boolean romance, boolean friend) {
        return MatchingSettingEntity.builder()
                .member(member)
                .romanceMatching(romance)
                .friendMatching(friend)
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public void update(boolean romance, boolean friend) {
        this.romanceMatching = romance;
        this.friendMatching = friend;
        this.updatedAt = LocalDateTime.now();
    }
}
