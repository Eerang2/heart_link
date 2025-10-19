package heart_link.application.member.repository;

import heart_link.application.member.repository.entity.MemberLocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberLocationRepository extends JpaRepository<MemberLocationEntity, Long> {
}
