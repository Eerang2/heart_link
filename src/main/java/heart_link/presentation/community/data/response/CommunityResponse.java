package heart_link.presentation.community.data.response;

import heart_link.application.community.repository.entity.CommunityEntity;
import heart_link.application.community.repository.entity.LikeEntity;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class CommunityResponse {
    private Long id;
    private String category;
    private String title;
    private String content;

    private Long writerId;
    private String writerName;
    private String writerProfileImageUrl;

    private String imageUrl; // 이미지 업로드 URL

    private int views;
    private int likes;
    private long commentsCount;

    private LocalDateTime createdAt;

    public static CommunityResponse of(CommunityEntity entity, String profileUrl,
                                       long likeCount, long commentCount) {
        return CommunityResponse.builder()
                .id(entity.getId())
                .category(entity.getCategory().name())
                .title(entity.getTitle())
                .content(entity.getContent())
                .writerId(entity.getWriter().getId())
                .writerName(entity.getWriter().getName())
                .writerProfileImageUrl(profileUrl)
                .imageUrl(entity.getImageUrl())
                .views(entity.getViews())
                .likes((int) likeCount)
                .commentsCount(commentCount)
                .createdAt(entity.getCreatedAt())
                .build();
    }
}


