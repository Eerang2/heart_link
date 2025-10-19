package heart_link.presentation.community.data.response;

import heart_link.application.community.repository.entity.CommentEntity;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class CommentResponse {

    private Long id;
    private Long writerId;
    private String writerName;
    private String writerProfileImageUrl;
    private String content;
    private LocalDateTime createdAt;

    public static CommentResponse from(CommentEntity entity, String profileUrl) {
        return CommentResponse.builder()
                .id(entity.getId())
                .writerId(entity.getWriter().getId())
                .writerName(entity.getWriter().getName())
                .writerProfileImageUrl(profileUrl)
                .content(entity.getContent())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
