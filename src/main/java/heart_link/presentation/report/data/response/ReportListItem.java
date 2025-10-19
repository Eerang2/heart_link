package heart_link.presentation.report.data.response;

public record ReportListItem(
        Long id,
        heart_link.application.report.enums.ReportStatus status,
        heart_link.application.report.enums.ReportType reportType,
        Long memberId, String reporterName,
        Long targetId, String targetName,
        Long chatroomId,
        String content,
        java.time.LocalDateTime createdAt,
        java.time.LocalDateTime reportedAt
) {
}
