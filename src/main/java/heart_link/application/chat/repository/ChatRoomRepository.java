package heart_link.application.chat.repository;

import heart_link.application.chat.repository.entity.ChatRoomEntity;
import heart_link.application.matching.repository.entity.MatchingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatRoomRepository extends JpaRepository<ChatRoomEntity, Long> {

    Optional<ChatRoomEntity> findByMatching(MatchingEntity matching);


    @Query(value = """
        SELECT matching_status, chatting_status
        FROM matching
        WHERE matching_id = :id
        """, nativeQuery = true)
    Optional<Object[]> findStatusesByMatchingId(@Param("id") Long matchingId);


    @Query(value = """
        SELECT
            cr.chat_room_id,
            cr.matching_id,
            CASE
                WHEN m.current_id = :requestMemberId THEN m.target_id
                ELSE m.current_id
            END AS opponent_member_id,
            u.name AS opponent_nickname,
            pi.url AS opponent_profile_image_url
        FROM chat_room cr
        JOIN matching m ON cr.matching_id = m.id
        JOIN member u ON u.member_key = (
            CASE
                WHEN m.current_id = :requestMemberId THEN m.target_id
                ELSE m.current_id
            END
        )
        LEFT JOIN profile_image pi ON pi.member_id = u.member_key AND pi.role = 'MAIN'
        WHERE (m.current_id = :requestMemberId OR m.target_id = :requestMemberId)
          AND m.matching_status = 'ACCEPTED'
          AND m.chatting_status = 'ACTIVE'
        """, nativeQuery = true)
    List<Object[]> findRoomsByRequestMemberId(@Param("requestMemberId") Long requestMemberId);

    @Query(value = """
        SELECT
            NULL,
            m.id,
            m.current_id,
            u.name,
            pi.url
        FROM matching m
        JOIN member u ON m.current_id = u.member_key
        LEFT JOIN profile_image pi ON pi.member_id = u.member_key AND pi.role = 'MAIN'
        WHERE m.target_id = :memberId
          AND m.matching_status = 'PENDING'
          AND m.chatting_status = 'REQUESTED'
        """, nativeQuery = true)
    List<Object[]> findPendingChatRequests(@Param("memberId") Long memberId);
}