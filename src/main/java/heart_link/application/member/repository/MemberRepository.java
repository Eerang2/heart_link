package heart_link.application.member.repository;

import heart_link.application.member.enums.Gender;
import heart_link.application.member.repository.entity.MemberEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<MemberEntity, Long> {

    Optional<MemberEntity> findByEmail(String email);

    @Query("SELECT m FROM MemberEntity m "
            + "WHERE m.id "
            + "NOT IN :excludeIds "
            + "AND m.id <> :currentUserId "
            + "AND m.gender = :oppositeGender "
            + "ORDER BY function('RAND')"
    )
    List<MemberEntity> findRandomCandidates(
            @Param("excludeIds") List<Long> excludeIds,
            @Param("currentUserId") Long currentUserId,
            @Param("oppositeGender") Gender oppositeGender,
            Pageable pageable
    );

    long countByIdIn(Collection<Long> ids);

    //    동시 수락이 겹쳐도 한 번만 차단되도록 PESSIMISTIC_WRITE로 가드.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MemberEntity m where m.id = :id")
    Optional<MemberEntity> findByIdForUpdate(@Param("id") Long id);
}
