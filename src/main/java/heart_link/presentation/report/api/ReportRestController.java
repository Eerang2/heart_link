package heart_link.presentation.report.api;

import heart_link.application.report.repository.entity.ReportEntity;
import heart_link.application.report.service.ReportService;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.presentation.report.data.request.ReportChattingRequest;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/on")
@RequiredArgsConstructor
public class ReportRestController {

    private final JwtUtil jwtUtil;
    private final ReportService reportService;

    @PostMapping("/report")
    public ResponseEntity<Void> report(@RequestBody ReportChattingRequest reportChattingRequest, HttpServletRequest request) {
        Long memberId = jwtUtil.getMemberId(request);
        ReportEntity report = new ReportEntity().toEntity(reportChattingRequest);

        reportService.createReport(report, memberId);
        return ResponseEntity.ok().build();
    }

}
