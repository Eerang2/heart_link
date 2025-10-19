package heart_link.presentation.chat.data.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatRoomListResponse {

    private Long chatRoomId;
    private Long matchingId;

    private Long opponentMemberId;           // 상대방 유저 ID
    private String opponentNickname;         // 상대방 이름
    private String opponentProfileImageUrl;  // 상대방 프로필 이미지

    private String lastMessage;              // 가장 마지막 메시지
    private int unreadMessageCount;          // 안 읽은 메시지 수
}
