package heart_link.application.member.repository.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "BLACK_LIST_TOKEN")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlackListEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "black_list_token_id")
    private Long id;

    @Column(nullable = false, unique = true)
    private Long refreshTokenId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private String value;

    @Column(updatable = false, nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime expiredAt;

    public static BlackListEntity of(RefreshTokenEntity refreshTokenEntity, String accessToken, LocalDateTime expiredAt) {
        return new BlackListEntity(refreshTokenEntity.getId(), refreshTokenEntity.getMemberId(), accessToken, LocalDateTime.now(), expiredAt);
    }

    public BlackListEntity(Long refreshTokenId, Long memberId, String value, LocalDateTime createdAt, LocalDateTime expiredAt) {
        this.refreshTokenId = refreshTokenId;
        this.memberId = memberId;
        this.value = value;
        this.createdAt = createdAt;
        this.expiredAt = expiredAt;
    }
}
