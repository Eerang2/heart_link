package heart_link.application.community.service;

import heart_link.application.community.repository.CommentRepository;
import heart_link.application.community.repository.CommunityRepository;
import heart_link.application.community.repository.entity.CommentEntity;
import heart_link.application.community.repository.entity.CommunityEntity;
import heart_link.application.member.enums.ImageRole;
import heart_link.application.member.repository.MemberRepository;
import heart_link.application.member.repository.ProfileImageRepository;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.entity.ProfileImageEntity;
import heart_link.presentation.community.data.response.CommentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final CommunityRepository communityRepository;
    private final MemberRepository memberRepository;
    private final ProfileImageRepository profileImageRepository;

    @Transactional
    public CommentResponse addComment(Long postId, Long memberId, String content) {
        CommunityEntity post = communityRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("게시글 없음"));
        MemberEntity writer = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("회원 없음"));

        CommentEntity comment = CommentEntity.builder()
                .post(post)
                .writer(writer)
                .content(content)
                .build();

        CommentEntity saved = commentRepository.save(comment);

        String profileUrl = profileImageRepository.findByMemberIdAndRole(writer.getId(), ImageRole.MAIN)
                .map(ProfileImageEntity::getUrl)
                .orElse(null);

        return CommentResponse.from(saved, profileUrl);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(Long postId) {
        CommunityEntity post = communityRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("게시글 없음"));

        return commentRepository.findByPostOrderByCreatedAtAsc(post)
                .stream()
                .map(c -> {
                    String profileUrl = profileImageRepository.findByMemberIdAndRole(
                                    c.getWriter().getId(), ImageRole.MAIN)
                            .map(ProfileImageEntity::getUrl)
                            .orElse(null);
                    return CommentResponse.from(c, profileUrl);
                })
                .toList();
    }

    @Transactional
    public void deleteComment(Long commentId, Long memberId) {
        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("댓글을 찾을 수 없습니다."));

        if (!comment.getWriter().getId().equals(memberId)) {
            throw new RuntimeException("본인 댓글만 삭제할 수 있습니다.");
        }

        commentRepository.delete(comment);
    }
}
