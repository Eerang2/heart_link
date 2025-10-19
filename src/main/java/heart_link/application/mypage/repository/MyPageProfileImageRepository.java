package heart_link.application.mypage.repository;

import heart_link.application.member.repository.entity.ProfileImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MyPageProfileImageRepository extends JpaRepository<ProfileImageEntity, Long> {

    List<ProfileImageEntity> findByMemberId(Long memberId);

    Optional<ProfileImageEntity> findByUrl(String url);
}
