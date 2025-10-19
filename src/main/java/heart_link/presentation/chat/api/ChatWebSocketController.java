package heart_link.presentation.chat.api;

import heart_link.application.chat.service.ChatService;
import heart_link.presentation.chat.data.request.ChatMessageRequest;
import heart_link.presentation.chat.data.response.ChatMessageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;


@RequiredArgsConstructor
@Controller
public class ChatWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;

    @MessageMapping("/chat.send.{roomId}")
    public void sendMessage(@DestinationVariable Long roomId, @Payload ChatMessageRequest message) {
        chatService.saveMessage(roomId, message);

        // builder 대신 정적 팩토리 메서드 사용
        ChatMessageResponse response = ChatMessageResponse.from(message);

        messagingTemplate.convertAndSend("/topic/chatroom." + roomId, response);
    }
}
