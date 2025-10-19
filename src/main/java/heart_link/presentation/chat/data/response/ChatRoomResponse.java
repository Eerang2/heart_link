package heart_link.presentation.chat.data.response;

import heart_link.application.chat.repository.entity.ChatRoomEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class ChatRoomResponse {

    private Long chatRoomId;

    private Long matchingId;

    private LocalDateTime createdAt;

    public static ChatRoomResponse of(Long chatRoomId, Long matchingId, LocalDateTime createdAt) {
        return ChatRoomResponse.builder()
                .chatRoomId(chatRoomId)
                .matchingId(matchingId)
                .createdAt(createdAt)
                .build();
    }

    public static ChatRoomResponse from(ChatRoomEntity entity) {
        return of(entity.getId(), entity.getMatching().getId(), entity.getCreatedAt()); // ✅
    }

}
