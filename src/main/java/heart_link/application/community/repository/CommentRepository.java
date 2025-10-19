package heart_link.application.community.repository;

import heart_link.application.community.repository.entity.CommentEntity;
import heart_link.application.community.repository.entity.CommunityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    List<CommentEntity> findByPostOrderByCreatedAtAsc(CommunityEntity post);

    void deleteByIdAndWriterId(Long commentId, Long writerId);

    long countByPostId(Long postId);

}
