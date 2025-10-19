package heart_link.presentation.chat.api;

import heart_link.application.chat.service.ChatService;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.presentation.chat.data.request.ChatMessageRequest;
import heart_link.presentation.chat.data.response.ChatMessageResponse;
import heart_link.presentation.chat.data.response.ChatRoomListResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/on/chat-rooms")
public class ChatRestController {

    private final ChatService chatService;
    private final JwtUtil jwtUtil;

    // 토큰에서 memberId 추출 공용 메서드
    private Long getMemberId(HttpServletRequest request) {
        String token = jwtUtil.extractAccessToken(request);
        Long memberId = jwtUtil.extractMemberId(token);
        log.debug("요청 memberId={}", memberId);
        return memberId;
    }

    // 채팅방 목록 조회
    @GetMapping
    public ResponseEntity<List<ChatRoomListResponse>> getChatRoomList(HttpServletRequest request) {
        Long requestMemberId = getMemberId(request);
        List<ChatRoomListResponse> chatRooms = chatService.getChatRoomsByRequestMemberId(requestMemberId);
        return ResponseEntity.ok(chatRooms);
    }

    // 채팅방 생성
    @PostMapping("/{matchingId}")
    public ResponseEntity<Long> createChatRoom(@PathVariable Long matchingId) {
        Long chatRoomId = chatService.createChatRoom(matchingId);
        return ResponseEntity.ok(chatRoomId);
    }

    // 채팅 메시지 저장
    @PostMapping("/{chatRoomId}/messages")
    public ResponseEntity<Void> saveMessage(
            @PathVariable Long chatRoomId,
            @RequestBody ChatMessageRequest request,
            HttpServletRequest httpRequest
    ) {
        Long senderId = getMemberId(httpRequest);
        ChatMessageRequest enriched = new ChatMessageRequest(senderId, request.getContent());
        chatService.saveMessage(chatRoomId, enriched);
        return ResponseEntity.ok().build();
    }

    // 채팅 메시지 조회
    @GetMapping("/{chatRoomId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(@PathVariable Long chatRoomId) {
        List<ChatMessageResponse> messages = chatService.getMessages(chatRoomId);
        return ResponseEntity.ok(messages);
    }

    // 읽음 처리
    @PostMapping("/{chatRoomId}/read")
    public ResponseEntity<Void> markMessagesAsRead(
            @PathVariable Long chatRoomId,
            HttpServletRequest request
    ) {
        Long memberId = getMemberId(request);
        chatService.markMessagesAsRead(chatRoomId, memberId);
        return ResponseEntity.ok().build();
    }

    // 요청받은 채팅 요청 목록 조회
    @GetMapping("/pending")
    public ResponseEntity<List<ChatRoomListResponse>> getPendingChatRequests(HttpServletRequest request) {
        Long memberId = getMemberId(request);
        List<ChatRoomListResponse> pendingRequests = chatService.getPendingChatRequests(memberId);
        return ResponseEntity.ok(pendingRequests);
    }

    // 채팅방 매칭 거절
    @PostMapping("/matchings/{matchingId}/reject")
    public ResponseEntity<Void> rejectMatching(@PathVariable Long matchingId) {
        chatService.rejectMatching(matchingId);
        return ResponseEntity.ok().build();
    }

    // 채팅방 매칭 수락
    @PostMapping("/matchings/{matchingId}/accept")
    public ResponseEntity<Void> acceptMatching(@PathVariable Long matchingId) {
        chatService.acceptMatching(matchingId);
        return ResponseEntity.ok().build();
    }
}
