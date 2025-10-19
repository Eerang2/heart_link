package heart_link.application.chat.service;

import heart_link.application.chat.repository.ChatMessageRepository;
import heart_link.application.chat.repository.ChatRoomRepository;
import heart_link.application.chat.repository.entity.ChatMessageEntity;
import heart_link.application.chat.repository.entity.ChatRoomEntity;
import heart_link.application.matching.enums.ChattingStatus;
import heart_link.application.matching.enums.MatchStatus;
import heart_link.application.matching.repository.MatchingRepository;
import heart_link.application.matching.repository.entity.MatchingEntity;
import heart_link.presentation.chat.data.request.ChatMessageRequest;
import heart_link.presentation.chat.data.response.ChatMessageResponse;
import heart_link.presentation.chat.data.response.ChatRoomListResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final MatchingRepository matchingRepository;


    public Long createChatRoom(Long matchingId) {
        Object[] result = chatRoomRepository.findStatusesByMatchingId(matchingId)
                .orElseThrow(() -> new IllegalArgumentException("매칭 정보가 존재하지 않습니다."));

        MatchStatus matchingStatus = MatchStatus.valueOf((String) result[0]);
        ChattingStatus chattingStatus = ChattingStatus.valueOf((String) result[1]);

        if (matchingStatus != MatchStatus.ACCEPTED || chattingStatus != ChattingStatus.ACTIVE) {
            throw new IllegalStateException("채팅 가능한 상태가 아닙니다.");
        }

        MatchingEntity matching = matchingRepository.findById(matchingId)
                .orElseThrow(() -> new IllegalArgumentException("매칭이 존재하지 않습니다."));

        return chatRoomRepository.findByMatching(matching)
                .map(ChatRoomEntity::getId)
                .orElseGet(() -> chatRoomRepository.save(ChatRoomEntity.of(matching)).getId());
    }

    public List<ChatRoomListResponse> getChatRoomsByRequestMemberId(Long requestMemberId) {
        List<Object[]> resultList = chatRoomRepository.findRoomsByRequestMemberId(requestMemberId);

        return resultList.stream().map(row -> {
            Long chatRoomId = ((Number) row[0]).longValue();
            Long matchingId = ((Number) row[1]).longValue();
            Long opponentId = ((Number) row[2]).longValue();
            String nickname = (String) row[3];
            String profileImage = (String) row[4];

            String lastMessage = chatMessageRepository
                    .findTopByChatRoomIdOrderBySentAtDesc(chatRoomId)
                    .map(ChatMessageEntity::getContent)
                    .orElse("");

            long unreadCount = chatMessageRepository.countUnreadMessages(chatRoomId, requestMemberId);

            return ChatRoomListResponse.builder()
                    .chatRoomId(chatRoomId)
                    .matchingId(matchingId)
                    .opponentMemberId(opponentId)
                    .opponentNickname(nickname)
                    .opponentProfileImageUrl(profileImage)
                    .lastMessage(lastMessage)
                    .unreadMessageCount((int) unreadCount)
                    .build();
        }).toList();
    }

    @Transactional
    public void saveMessage(Long chatRoomId, ChatMessageRequest request) {
        ChatRoomEntity chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new IllegalArgumentException("채팅방이 존재하지 않습니다."));
        ChatMessageEntity message = ChatMessageEntity.from(request, chatRoom);
        chatMessageRepository.save(message);
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(Long chatRoomId) {
        return chatMessageRepository.findByChatRoomIdOrderBySentAtAsc(chatRoomId)
                .stream()
                .map(ChatMessageResponse::from)
                .toList();
    }

    // 초대받은 채팅방 목록
    public List<ChatRoomListResponse> getPendingChatRequests(Long memberId) {
        List<Object[]> resultList = chatRoomRepository.findPendingChatRequests(memberId);

        return resultList.stream().map(row -> ChatRoomListResponse.builder()
                .chatRoomId(null)
                .matchingId(((Number) row[1]).longValue())
                .opponentMemberId(((Number) row[2]).longValue())
                .opponentNickname((String) row[3])
                .opponentProfileImageUrl((String) row[4])
                .lastMessage(null)
                .unreadMessageCount(0)
                .build()
        ).toList();
    }

    @Transactional
    public void acceptMatching(Long matchingId) {
        MatchingEntity matching = matchingRepository.findById(matchingId)
                .orElseThrow(() -> new IllegalArgumentException("매칭이 존재하지 않습니다."));

        matching.updateAcceptedAt();
        matchingRepository.save(matching);

        chatRoomRepository.save(ChatRoomEntity.of(matching));
    }

    @Transactional
    public void rejectMatching(Long matchingId) {
        MatchingEntity matching = matchingRepository.findById(matchingId)
                .orElseThrow(() -> new IllegalArgumentException("매칭이 존재하지 않습니다."));

        matching.updateRejectedAt(MatchStatus.REJECTED, ChattingStatus.REJECTED);
        matchingRepository.save(matching);
    }

    @Transactional
    public void markMessagesAsRead(Long chatRoomId, Long memberId) {
        chatMessageRepository.markMessagesAsRead(chatRoomId, memberId);
    }
}
