package heart_link.application.feedback.service;

import heart_link.application.feedback.repository.FeedbackRepository;
import heart_link.application.feedback.repository.entity.FeedbackEntity;
import heart_link.application.notice.enums.Status;
import heart_link.presentation.feedback.data.request.FeedbackRequest;
import heart_link.presentation.feedback.data.response.FeedbackResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // ⬅️ 클래스 기본은 조회 전용
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    @Transactional // ⬅️ 쓰기 작업만 readOnly 해제
    public void createFeedback(FeedbackRequest feedbackReq,Long memberId) {
        feedbackRepository.save(new FeedbackEntity().toEntity(feedbackReq,memberId));
    }

    public FeedbackResponse getFeedbackById(Long id) {
        FeedbackEntity feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 피드백은 존재하지 않습니다."));
        return FeedbackResponse.from(feedback);
    }


    public List<FeedbackResponse> getAllFeedback() {
        return feedbackRepository.findByStatus(Status.ACTIVE).stream()
                .map(FeedbackResponse::from)
                .toList();
    }

    public List<FeedbackResponse> getMyFeedback(Long memberKey) {
        return feedbackRepository.findAllByMemberKeyAndStatus(memberKey, Status.ACTIVE)
                .stream()
                .map(FeedbackResponse::from)
                .toList();
    }

    @Transactional // ⬅️ 쓰기 컨텍스트
    public void updateFeedback(Long id, FeedbackRequest request) {
        FeedbackEntity feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("피드백을 찾을 수 없습니다."));

        feedback.update(request.getTitle(), request.getContent());
    }

    @Transactional // ⬅️ 쓰기 컨텍스트
    public void deleteFeedback(Long id) {
        FeedbackEntity feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("피드백을 찾을 수 없습니다."));
        feedback.delete();
    }
}
