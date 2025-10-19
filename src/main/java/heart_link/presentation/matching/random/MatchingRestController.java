package heart_link.presentation.matching.random;

import heart_link.application.matching.MatchingService;
import heart_link.application.matching.enums.StrategyType;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.presentation.matching.random.data.request.MatchingHistoryBulkRequest;
import heart_link.presentation.matching.random.data.response.MatchingProfileResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/on/matching")
@RequiredArgsConstructor
public class MatchingRestController {

    private final MatchingService matchingService;
    private final JwtUtil jwtUtil;

    /**
     * 랜덤 매칭용 유저 추천 리스트 (20명 단위 페이징)
     *
     * @param page 요청 페이지 번호 (0부터 시작)
     */
    @GetMapping("/recommend")
    public List<MatchingProfileResponse> getRecommendedProfiles(@RequestParam(defaultValue = "0") int page,
                                                                HttpServletRequest request) {
        Long memberId = jwtUtil.getMemberId(request);

        return matchingService.getRandomProfiles(StrategyType.RANDOM, memberId, page);
    }

    /**
     * 매칭에서 채팅 요청
     */
    @PostMapping("/request/{targetId}")
    public ResponseEntity<Void> requestMatching(@PathVariable("targetId") Long targetId, HttpServletRequest request) {
        Long memberId = jwtUtil.getMemberId(request);
        matchingService.requestChatting(memberId, targetId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/history/bulk")
    public ResponseEntity<Void> saveBulk(@RequestBody MatchingHistoryBulkRequest req,
                                         HttpServletRequest request) {
        Long memberId = jwtUtil.getMemberId(request);
        if (req.profileIds() == null || req.profileIds().isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        matchingService.saveBulk(memberId, req.profileIds());
        return ResponseEntity.ok().build();
    }

}
