package heart_link.application.member.repository.impl;

import heart_link.application.member.repository.entity.MemberBanHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface MemberBanHistoryRepository extends JpaRepository<MemberBanHistoryEntity, Long> {
    List<MemberBanHistoryEntity> findByMemberKeyOrderByIdDesc(Long memberKey);
}