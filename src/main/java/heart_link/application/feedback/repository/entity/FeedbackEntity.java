package heart_link.application.feedback.repository.entity;

import heart_link.application.notice.enums.Status;
import heart_link.presentation.feedback.data.request.FeedbackRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "feedback")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feedback_id")
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Long memberKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    public FeedbackEntity toEntity(FeedbackRequest feedbackRequest,Long memberId) {
        return builder()
                .id(id)
                .title(feedbackRequest.getTitle())
                .content(feedbackRequest.getContent())
                .createdAt(LocalDateTime.now())
                .memberKey(memberId)
                .status(status)
                .build();
    }
    public void update(String title, String content) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("제목은 비어 있을 수 없습니다.");
        }
        this.title = title;
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }
    public void delete(){
        this.status = Status.INACTIVE;
        this.deletedAt = LocalDateTime.now();
    }

}
