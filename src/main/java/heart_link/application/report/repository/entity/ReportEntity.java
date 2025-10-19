package heart_link.application.report.repository.entity;

import heart_link.application.report.enums.ReportStatus;
import heart_link.application.report.enums.ReportType;
import heart_link.presentation.report.data.request.ReportChattingRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "REPORT")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReportEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long id;

    @Column(nullable = false)
    private Long targetId;

    @Column(nullable = false)
    private Long chatroomId;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ReportType reportType;

    @Column(nullable = false)
    private String content;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime reportedAt;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ReportStatus status;


    public ReportEntity toEntity(ReportChattingRequest request) {
        return ReportEntity.builder()
                .targetId(request.getTargetMemberId())
                .chatroomId(request.getChatRoomId())
                .reportType(request.getReasonType())
                .content(request.getContent())
                .build();

    }

    public static ReportEntity of(ReportEntity entity, Long memberId) {
        return ReportEntity.builder()
                .targetId(entity.targetId)
                .chatroomId(entity.chatroomId)
                .reportType(entity.reportType)
                .content(entity.content)
                .memberId(memberId)
                .createdAt(LocalDateTime.now())
                .reportedAt(null)
                .status(ReportStatus.PENDING)
                .build();

    }

    /**
     * 수락 전환
     */
    public void accept() {
        ensurePending();
        this.status = ReportStatus.ACCEPTED;
        this.reportedAt = LocalDateTime.now();
    }

    /**
     * 거절 전환
     */
    public void reject() {
        ensurePending();
        this.status = ReportStatus.REJECTED;
        this.reportedAt = LocalDateTime.now();
    }

    private void ensurePending() {
        if (this.status != ReportStatus.PENDING) {
            throw new IllegalStateException("이미 처리된 신고입니다. id=" + id);
        }
    }
}
