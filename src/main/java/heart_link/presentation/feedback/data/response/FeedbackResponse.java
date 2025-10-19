package heart_link.presentation.feedback.data.response;

import heart_link.application.feedback.repository.entity.FeedbackEntity;
import heart_link.application.notice.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class FeedbackResponse {
    private Long id;
    private String title;
    private String content;
    private LocalDateTime createdAt;
    private Long memberKey;
    private Status status;
    private String memberId;


    public static FeedbackResponse from(FeedbackEntity feedbackEntity) {
        return FeedbackResponse.builder()
                .id(feedbackEntity.getId())
                .title(feedbackEntity.getTitle())
                .content(feedbackEntity.getContent())
                .createdAt(feedbackEntity.getCreatedAt())
                .memberKey(feedbackEntity.getMemberKey())
                .status(feedbackEntity.getStatus())
                .build();
    }
}
