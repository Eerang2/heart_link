package heart_link.application.member.repository.impl;

import heart_link.application.files.data.ImageDto;
import heart_link.application.member.enums.ImageRole;
import heart_link.application.member.repository.MemberProfileRepositoryCustom;
import heart_link.application.member.repository.entity.InterestEntity;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.entity.MemberLocationEntity;
import heart_link.application.member.repository.entity.ProfileImageEntity;
import heart_link.presentation.member.data.response.ProfileResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberProfileRepositoryImpl implements MemberProfileRepositoryCustom {

    @PersistenceContext
    private final EntityManager em;

    @Override
    public ProfileResponse getUserModalProfile(Long memberId) {
        if (memberId == null) {
            throw new IllegalArgumentException("memberId must not be null");
        }

        // 1) Member + Location (lat/lng 제외, city/district만 필요)
        MemberEntity member = em.find(MemberEntity.class, memberId);
        if (member == null) {
            throw new IllegalArgumentException("존재하지 않는 회원입니다. memberId=" + memberId);
        }

        MemberLocationEntity location = findLocation(memberId);
        if (location == null
                || isBlank(location.getCity())
                || isBlank(location.getDistrict())) {
            throw new IllegalArgumentException("위치 정보(city/district)가 누락되었습니다. memberId=" + memberId);
        }

        // 2) Interests
        List<InterestEntity> interests = findInterests(memberId);
        if (interests == null || interests.isEmpty()) {
            throw new IllegalArgumentException("관심사가 최소 1개 이상 필요합니다. memberId=" + memberId);
        }
        List<String> interestTags = interests.stream()
                .map(InterestEntity::getTag)
                .filter(tag -> !isBlank(tag))
                .toList();
        if (interestTags.isEmpty()) {
            throw new IllegalArgumentException("관심사 태그가 비어있습니다. memberId=" + memberId);
        }

        // 3) Images
        List<ProfileImageEntity> images = findImages(memberId);
        if (images == null || images.isEmpty()) {
            throw new IllegalArgumentException("프로필 이미지는 최소 1장 이상 필요합니다. memberId=" + memberId);
        }

        // MAIN 우선 정렬
        List<ImageDto> imageDtos = images.stream()
                .filter(e -> e.getUrl() != null && !e.getUrl().isBlank())
                .sorted(Comparator.<ProfileImageEntity, Boolean>comparing(
                        e -> e.getRole() != null && e.getRole() == ImageRole.MAIN
                ).reversed())
                .map(e -> ImageDto.builder()
                        .url(e.getUrl())
                        .type(e.getType())
                        .role(e.getRole())
                        .build())
                .toList();

        // 필수값 검증 (name, age)
        if (isBlank(member.getName())) {
            throw new IllegalArgumentException("이름이 비어있습니다. memberId=" + memberId);
        }
        if (member.getAge() <= 0) {
            throw new IllegalArgumentException("나이가 유효하지 않습니다. memberId=" + memberId);
        }

        // DTO 조립 (위경도 제외)
        return ProfileResponse.builder()
                .memberId(member.getId())
                .name(member.getName())
                .age(member.getAge())
                .city(location.getCity())
                .district(location.getDistrict())
                .images(imageDtos)
                .interests(interestTags)
                .build();
    }

    private MemberLocationEntity findLocation(Long memberId) {
        try {
            TypedQuery<MemberLocationEntity> q = em.createQuery(
                    "SELECT l FROM MemberLocationEntity l WHERE l.memberId = :memberId",
                    MemberLocationEntity.class
            );
            q.setParameter("memberId", memberId);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    private List<InterestEntity> findInterests(Long memberId) {
        TypedQuery<InterestEntity> q = em.createQuery(
                "SELECT i FROM InterestEntity i WHERE i.memberId = :memberId",
                InterestEntity.class
        );
        q.setParameter("memberId", memberId);
        return q.getResultList();
    }

    private List<ProfileImageEntity> findImages(Long memberId) {
        TypedQuery<ProfileImageEntity> q = em.createQuery(
                "SELECT p FROM ProfileImageEntity p WHERE p.memberId = :memberId",
                ProfileImageEntity.class
        );
        q.setParameter("memberId", memberId);
        return q.getResultList();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
