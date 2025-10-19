package heart_link.presentation.community.api;

import heart_link.application.community.service.CommentService;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.presentation.community.data.response.CommentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/on/community/posts/{postId}/comments")
public class CommentRestController {

    private final CommentService commentService;
    private final JwtUtil jwtUtil;

    private Long getMemberId(HttpServletRequest request) {
        String token = jwtUtil.extractAccessToken(request);
        return jwtUtil.extractMemberId(token);
    }

    // 댓글 작성
    @PostMapping
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long postId,
            @RequestBody String content,
            HttpServletRequest request
    ) {
        Long memberId = getMemberId(request);
        CommentResponse response = commentService.addComment(postId, memberId, content);
        return ResponseEntity.ok(response);
    }

    // 댓글 조회
    @GetMapping
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.getComments(postId));
    }

    // 댓글 삭제
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long postId,   // postId는 경로에 있지만 여기서는 검증용 (optional)
            @PathVariable Long commentId,
            HttpServletRequest request
    ) {
        Long memberId = getMemberId(request);
        commentService.deleteComment(commentId, memberId);
        return ResponseEntity.ok().build();
    }
}
