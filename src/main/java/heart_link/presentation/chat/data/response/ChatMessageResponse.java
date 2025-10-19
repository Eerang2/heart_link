package heart_link.presentation.chat.data.response;

import heart_link.application.chat.repository.entity.ChatMessageEntity;
import heart_link.presentation.chat.data.request.ChatMessageRequest;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ChatMessageResponse {
    private Long messageId;
    private Long senderId;
    private String content;
    private boolean isRead;
    private LocalDateTime sentAt;

    /** Entity → Response (DB 조회/저장 이후) */
    public static ChatMessageResponse from(ChatMessageEntity entity) {
        return ChatMessageResponse.builder()
                .messageId(entity.getId())
                .senderId(entity.getSenderId())
                .content(entity.getContent())
                .isRead(entity.isRead())
                .sentAt(entity.getSentAt())
                .build();
    }

    /** Request DTO → Response (WebSocket 송신 시) */
    public static ChatMessageResponse from(ChatMessageRequest req) {
        return ChatMessageResponse.builder()
                .senderId(req.getSenderId())
                .content(req.getContent())
                .isRead(false)                // 방금 전송한 메시지는 기본 false
                .sentAt(LocalDateTime.now())  // 송신 시각 서버에서 생성
                .build();
    }
}
