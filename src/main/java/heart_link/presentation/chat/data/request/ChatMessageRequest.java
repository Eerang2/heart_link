package heart_link.presentation.chat.data.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ChatMessageRequest {

    private Long senderId;
    private String content;

    public ChatMessageRequest(Long senderId, String content) {
        this.senderId = senderId;
        this.content = content;
    }
}


