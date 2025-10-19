package heart_link.presentation.feedback.api;

import heart_link.application.feedback.service.FeedbackService;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.presentation.feedback.data.request.FeedbackRequest;
import heart_link.presentation.feedback.data.response.FeedbackResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor

public class FeedbackRestController {

    private final FeedbackService feedbackService;
    private final JwtUtil jwtUtil;

    // 모든 피드백 조회 (어드민)
    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }
    // 피드백 조회 (유저)
    @GetMapping("/my")
    public ResponseEntity<List<FeedbackResponse>> getMyFeedback(
            HttpServletRequest request
    ) {
        Long memberId = jwtUtil.getMemberId(request);

        return ResponseEntity.ok(feedbackService.getMyFeedback(memberId));
    }
    // 피드백 등록
    @PostMapping("/create")
    public ResponseEntity<Void> createFeedback(
            @Valid @RequestBody FeedbackRequest feedRequest,
            HttpServletRequest request
    ) {
        Long memberId = jwtUtil.getMemberId(request);
        feedbackService.createFeedback(feedRequest,memberId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    // 피드백 디테일 조회
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable Long id) {
        FeedbackResponse response = feedbackService.getFeedbackById(id);
        return ResponseEntity.ok(response);
    }


    // 피드백 수정
    @PatchMapping("/{id}/update")
    public ResponseEntity<Void> updateFeedback(@PathVariable Long id, @Valid @RequestBody FeedbackRequest request) {
        feedbackService.updateFeedback(id, request);
        return ResponseEntity.ok().build();
    }

    // 피드백 삭제
    @PatchMapping("/{id}/delete")
    public ResponseEntity<Void> deleteFeedback(@PathVariable Long id) {

        feedbackService.deleteFeedback(id);
        return ResponseEntity.noContent().build();
    }
}
