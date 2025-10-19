package heart_link.presentation.notice.data.response;

import heart_link.application.notice.repository.entity.NoticeEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
public class NoticeResponse {
    private Long id;
    private String title;
    private String content;
    private LocalDateTime createdAt;


    public static NoticeResponse from(NoticeEntity noticeEntity) {
        return NoticeResponse.builder()
                .id(noticeEntity.getId())
                .title(noticeEntity.getTitle())
                .content(noticeEntity.getContent())
                .createdAt(noticeEntity.getCreatedAt())
                .build();
    }
}
