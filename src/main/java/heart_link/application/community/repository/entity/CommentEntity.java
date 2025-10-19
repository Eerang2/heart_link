package heart_link.application.community.repository.entity;

import heart_link.application.member.repository.entity.MemberEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "COMMUNITY_COMMENT")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private CommunityEntity post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "writer_id", nullable = false)
    private MemberEntity writer;

    @Column(nullable = false, length = 2000)
    private String content;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
