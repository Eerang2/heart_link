package heart_link.presentation.report.data.request;

import heart_link.application.report.enums.ReportType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportChattingRequest {

    private Long targetMemberId;
    private Long chatRoomId;
    private ReportType reasonType;               // "SPAM" | "ABUSE" | ...
    private String content;               // 신고 상세 내용 (서버가 description이면 필드명 바꾸세요)
    private String evidenceUrl;             // 선택: 외부 증빙 URL
    private String pageUrl;                   // 신고 발생 위치
    private List<MessageSampleRequest> messageSamples; // 선택: 최근 대화 샘플
}


