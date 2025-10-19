package heart_link.application.matching.repository.entity;

import heart_link.application.matching.enums.ChattingStatus;
import heart_link.application.matching.enums.MatchStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "MATCHING")
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MatchingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long currentId;     // 본인 id
    private Long targetId;      // 상대 id

    @Enumerated(EnumType.STRING)
    private MatchStatus matchingStatus;

    @Enumerated(EnumType.STRING)
    private ChattingStatus chattingStatus;

    private LocalDateTime createdAt;    // 요청 시간
    private LocalDateTime acceptedAt;   // 수락 시간
    private LocalDateTime rejectedAt;   // 거절 시간


    public static MatchingEntity ofRequest(Long currentId, Long targetId) {
        return MatchingEntity.builder()
                .currentId(currentId)
                .targetId(targetId)
                .matchingStatus(MatchStatus.PENDING)
                .chattingStatus(ChattingStatus.REQUESTED)
                .createdAt(LocalDateTime.now())
                .build();
    }

    public void updateAcceptedAt() {
        this.matchingStatus = MatchStatus.ACCEPTED;
        this.chattingStatus = ChattingStatus.ACTIVE;
        this.acceptedAt = LocalDateTime.now();
    }


    // 거절 or 차단
    public void updateRejectedAt(MatchStatus matchStatus,
                                 ChattingStatus chattingStatus
    ) {
        this.matchingStatus = matchStatus;
        this.chattingStatus = chattingStatus;
        this.rejectedAt = LocalDateTime.now();
    }

}
