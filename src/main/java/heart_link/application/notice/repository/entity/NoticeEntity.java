package heart_link.application.notice.repository.entity;

import heart_link.application.notice.enums.Status;
import heart_link.presentation.notice.data.request.NoticeRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notice")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoticeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    public NoticeEntity toEntity(NoticeRequest noticeRequest) {
        return builder()
                .id(id)
                .title(noticeRequest.getTitle())
                .content(noticeRequest.getContent())
                .status(Status.ACTIVE)
                .createdAt(LocalDateTime.now())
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
