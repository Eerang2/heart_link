package heart_link.application.matching.repository.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "MATCHING_HISTORY")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchingHistoryEntity {

    @Id
    @GeneratedValue
    @Column(name = "matching_history_key")
    private Long id;

    @Column(nullable = false)
    private Long currentId;   // 추천 받은 유저

    @Column(nullable = false)
    private Long matchedId;     // 추천된 상대 유저

    @Column(updatable = false, nullable = false)
    private LocalDateTime matchedAt;

    public static MatchingHistoryEntity of(Long from, Long to) {
        return MatchingHistoryEntity.builder()
                .currentId(from)
                .matchedId(to)
                .matchedAt(LocalDateTime.now())
                .build();
    }
}
