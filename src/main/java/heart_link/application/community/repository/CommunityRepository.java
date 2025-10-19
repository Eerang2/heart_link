package heart_link.application.community.repository;

import heart_link.application.community.repository.entity.CommunityEntity;
import heart_link.application.community.enums.CommunityCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommunityRepository extends JpaRepository<CommunityEntity, Long> {

    // 카테고리별 게시글 최신순 조회
    List<CommunityEntity> findByCategoryOrderByCreatedAtDesc(CommunityCategory category);

}
