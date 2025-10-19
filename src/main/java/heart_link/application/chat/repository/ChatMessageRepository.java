package heart_link.application.chat.repository;

import heart_link.application.chat.repository.entity.ChatMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository extends JpaRepository<ChatMessageEntity, Long> {

    List<ChatMessageEntity> findByChatRoomIdOrderBySentAtAsc(Long chatRoomId);

    // 마지막 메세지
    Optional<ChatMessageEntity> findTopByChatRoomIdOrderBySentAtDesc(Long chatRoomId);

    // 안 읽은 메시지 수
    @Query("""
    SELECT COUNT(m) FROM ChatMessageEntity m
    WHERE m.chatRoom.id = :chatRoomId
      AND m.senderId != :memberId
      AND m.isRead = false
    """)
    long countUnreadMessages(@Param("chatRoomId") Long chatRoomId, @Param("memberId") Long memberId);

    // 읽음 처리
    @Modifying
    @Query("""
    UPDATE ChatMessageEntity m
    SET m.isRead = true
    WHERE m.chatRoom.id = :chatRoomId
      AND m.senderId != :memberId
      AND m.isRead = false
    """)
    void markMessagesAsRead(@Param("chatRoomId") Long chatRoomId, @Param("memberId") Long memberId);
}
