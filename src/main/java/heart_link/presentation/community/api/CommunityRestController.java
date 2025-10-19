package heart_link.presentation.community.api;

import heart_link.application.community.enums.CommunityCategory;
import heart_link.application.community.service.CommunityService;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.presentation.community.data.request.CommunityRequest;
import heart_link.presentation.community.data.response.CommunityResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/on/community")
public class CommunityRestController {

    private final CommunityService communityService;
    private final JwtUtil jwtUtil;

    // memberId 추출 공용 메서드
    private Long getMemberId(HttpServletRequest request) {
        String token = jwtUtil.extractAccessToken(request);
        Long memberId = jwtUtil.extractMemberId(token);
        log.debug("요청 memberId={}", memberId);
        return memberId;
    }

    /**
     * 글쓰기
     */
    @PostMapping(value = "/posts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Long> createPost(
            @RequestPart("request") CommunityRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            HttpServletRequest httpRequest
    ) throws IOException {
        Long memberId = getMemberId(httpRequest);
        Long postId = communityService.createPost(memberId, request, image);
        return ResponseEntity.ok(postId);
    }

    /**
     * 전체 글 조회
     */
    @GetMapping("/posts")
    public ResponseEntity<List<CommunityResponse>> getPosts() {
        return ResponseEntity.ok(communityService.getPosts());
    }

    /**
     * 카테고리별 글 조회
     */
    @GetMapping("/posts/category/{category}")
    public ResponseEntity<List<CommunityResponse>> getPostsByCategory(@PathVariable String category) {
        CommunityCategory communityCategory = CommunityCategory.valueOf(category.toUpperCase());
        return ResponseEntity.ok(communityService.getPostsByCategory(communityCategory));
    }

    /**
     * 단건 조회
     */
    @GetMapping("/posts/{id}")
    public ResponseEntity<CommunityResponse> getPost(@PathVariable Long id) {
        return ResponseEntity.ok(communityService.getPost(id));
    }

    // 게시글 조회수 증가
    @PostMapping("/{postId}/view")
    public ResponseEntity<Void> increaseView(@PathVariable Long postId) {
        communityService.increaseView(postId);
        return ResponseEntity.ok().build();
    }

    // 좋아요
    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> toggleLike(
            @PathVariable Long postId,
            HttpServletRequest request
    ) {
        Long memberId = getMemberId(request);
        communityService.toggleLike(postId, memberId);
        return ResponseEntity.ok().build();
    }

    // 좋아요 개수 조회
    @GetMapping("/{postId}/like/count")
    public ResponseEntity<Long> getLikeCount(@PathVariable Long postId) {
        long count = communityService.getLikeCount(postId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/{postId}/like/status")
    public ResponseEntity<Boolean> hasUserLiked(
            @PathVariable Long postId,
            HttpServletRequest request
    ) {
        Long memberId = getMemberId(request);
        boolean liked = communityService.hasUserLiked(postId, memberId);
        return ResponseEntity.ok(liked);
    }

    // 게시글 수정
    @PutMapping(value = "/posts/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updatePost(
            @PathVariable Long id,
            @RequestPart("request") CommunityRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            HttpServletRequest httpRequest
    ) throws IOException {
        Long memberId = getMemberId(httpRequest);
        communityService.updatePost(id, memberId, request, image);
        return ResponseEntity.ok().build();
    }

    // 게시글 삭제
    @DeleteMapping("/posts/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        Long memberId = getMemberId(httpRequest);
        communityService.deletePost(id, memberId);
        return ResponseEntity.ok().build();
    }
}
