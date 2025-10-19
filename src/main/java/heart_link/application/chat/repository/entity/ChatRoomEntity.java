package heart_link.application.chat.repository.entity;

import heart_link.application.matching.repository.entity.MatchingEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "CHAT_ROOM")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoomEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chat_room_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matching_id", nullable = false, unique = true)
    private MatchingEntity matching;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public static ChatRoomEntity of(MatchingEntity matching) {
        return ChatRoomEntity.builder()
                .matching(matching)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
