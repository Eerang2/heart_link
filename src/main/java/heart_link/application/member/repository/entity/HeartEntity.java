package heart_link.application.member.repository.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "HEART")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeartEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "heart_id")
    private Long id;

    private Long memberId;
    private Long targetId;
    private LocalDateTime heartedAt;

    public HeartEntity(Long memberId, Long targetId) {
        this.memberId = memberId;
        this.targetId = targetId;
        this.heartedAt = LocalDateTime.now();
    }

    public static HeartEntity of(Long memberId, Long targetId) {
        return new HeartEntity(memberId, targetId);
    }
}
