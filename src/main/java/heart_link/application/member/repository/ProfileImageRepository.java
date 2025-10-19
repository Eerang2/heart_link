package heart_link.application.member.repository;

import heart_link.application.member.enums.ImageRole;
import heart_link.application.member.repository.entity.ProfileImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileImageRepository extends JpaRepository<ProfileImageEntity, Long> {

    @Query("SELECT p FROM ProfileImageEntity p " +
            "WHERE p.memberId = :memberId " +
            "AND p.role = :role")
    Optional<ProfileImageEntity> findByMemberIdAndRole(@Param("memberId") Long memberId,
                                                       @Param("role") ImageRole role);

}
