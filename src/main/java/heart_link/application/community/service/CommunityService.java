package heart_link.application.community.service;

import heart_link.application.community.enums.CommunityCategory;
import heart_link.application.community.repository.CommentRepository;
import heart_link.application.community.repository.CommunityRepository;
import heart_link.application.community.repository.LikeRepository;
import heart_link.application.community.repository.entity.CommunityEntity;
import heart_link.application.community.repository.entity.LikeEntity;
import heart_link.application.member.enums.ImageRole;
import heart_link.application.member.repository.ProfileImageRepository;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.MemberRepository;
import heart_link.presentation.community.data.request.CommunityRequest;
import heart_link.presentation.community.data.response.CommunityResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommunityService {

    private final CommunityRepository communityRepository;
    private final MemberRepository memberRepository;
    private final ProfileImageRepository profileImageRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;

    private final String uploadDir = System.getProperty("user.dir") + "/uploads/community"; // 일단 절대경로

    @Transactional
    public Long createPost(Long memberId, CommunityRequest request, MultipartFile image) throws IOException {
        MemberEntity writer = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 없음"));

        String imageUrl = saveImage(image);

        CommunityEntity entity = CommunityEntity.of(
                writer,
                CommunityCategory.valueOf(request.getCategory().toUpperCase()),
                request.getTitle(),
                request.getContent()
        );

        entity.setImageUrl(imageUrl); // 이미지 경로 저장

        return communityRepository.save(entity).getId();
    }

    /**
     * 전체 게시글 조회 (최신순)
     */
    @Transactional
    public List<CommunityResponse> getPosts() {
        return communityRepository.findAll()
                .stream()
                .map(entity -> {
                    String profileUrl = profileImageRepository
                            .findByMemberIdAndRole(entity.getWriter().getId(), ImageRole.MAIN)
                            .map(img -> img.getUrl())
                            .orElse(null);

                    long likeCount = likeRepository.countByPostId(entity.getId());
                    long commentCount = commentRepository.countByPostId(entity.getId());

                    return CommunityResponse.of(entity, profileUrl, likeCount, commentCount);
                })
                .toList();
    }

    /**
     * 카테고리별 게시글 조회 (최신순)
     */
    @Transactional
    public List<CommunityResponse> getPostsByCategory(CommunityCategory category) {
        return communityRepository.findByCategoryOrderByCreatedAtDesc(category)
                .stream()
                .map(entity -> {
                    String profileUrl = profileImageRepository
                            .findByMemberIdAndRole(entity.getWriter().getId(), ImageRole.MAIN)
                            .map(img -> img.getUrl())
                            .orElse(null);

                    long likeCount = likeRepository.countByPostId(entity.getId());
                    long commentCount = commentRepository.countByPostId(entity.getId());

                    return CommunityResponse.of(entity, profileUrl, likeCount, commentCount);
                })
                .toList();
    }

    /**
     * 단건 조회
     */
    @Transactional
    public CommunityResponse getPost(Long postId) {
        CommunityEntity entity = communityRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("게시글 없음"));

        String profileUrl = profileImageRepository
                .findByMemberIdAndRole(entity.getWriter().getId(), ImageRole.MAIN)
                .map(img -> img.getUrl())
                .orElse(null);

        long likeCount = likeRepository.countByPostId(entity.getId());
        long commentCount = commentRepository.countByPostId(entity.getId());

        return CommunityResponse.of(entity, profileUrl, likeCount, commentCount);
    }

    // 조회수 증가
    @Transactional
    public void increaseView(Long postId) {
        CommunityEntity post = communityRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("게시글 없음"));
        post.increaseViews();
    }

    // 좋아요 토글
    @Transactional
    public void toggleLike(Long postId, Long memberId) {
        boolean alreadyLiked = likeRepository.existsByPostIdAndMemberId(postId, memberId);

        if (alreadyLiked) {
            likeRepository.deleteByPostIdAndMemberId(postId, memberId);
        } else {
            likeRepository.save(new LikeEntity(postId, memberId));
        }
    }

    // 좋아요 개수 조회
    @Transactional
    public long getLikeCount(Long postId) {
        return likeRepository.countByPostId(postId);
    }

    @Transactional
    public boolean hasUserLiked(Long postId, Long memberId) {
        return likeRepository.existsByPostIdAndMemberId(postId, memberId);
    }

    @Transactional
    public void updatePost(Long postId, Long memberId, CommunityRequest request, MultipartFile image) throws IOException {
        CommunityEntity post = communityRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("게시글 없음"));

        if (!post.getWriter().getId().equals(memberId)) {
            throw new IllegalStateException("본인 게시글만 수정할 수 있습니다.");
        }

        String imageUrl = saveImage(image);

        post.update(
                CommunityCategory.valueOf(request.getCategory().toUpperCase()),
                request.getTitle(),
                request.getContent(),
                imageUrl
        );
    }

    @Transactional
    public void deletePost(Long postId, Long memberId) {
        CommunityEntity post = communityRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("게시글 없음"));

        if (!post.getWriter().getId().equals(memberId)) {
            throw new IllegalStateException("본인 게시글만 삭제할 수 있습니다.");
        }

        communityRepository.delete(post);
    }

    private String saveImage(MultipartFile image) throws IOException {
        if (image == null || image.isEmpty()) {
            return null;
        }

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 확장자 추출
        String original = image.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }

        // 파일명 = UUID + 확장자
        String fileName = UUID.randomUUID() + ext;

        File dest = new File(dir, fileName);
        image.transferTo(dest);

        return "/uploads/community/" + fileName; // 프론트에서 접근할 URL
    }
}
