package heart_link.application.mypage.service;

import heart_link.application.es.data.EsProfileUpdateParam;
import heart_link.application.es.service.MemberProfileEsService;
import heart_link.application.files.FileUpload;
import heart_link.application.member.enums.ImageRole;
import heart_link.application.member.repository.InterestRepository;
import heart_link.application.member.repository.MemberRepository;
import heart_link.application.member.repository.entity.InterestEntity;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.entity.ProfileImageEntity;
import heart_link.application.mypage.repository.MatchingSettingRepository;
import heart_link.application.mypage.repository.MyPageProfileImageRepository;
import heart_link.application.mypage.repository.entity.MatchingSettingEntity;
import heart_link.presentation.mypage.data.response.MatchingSettingResponse;
import heart_link.presentation.mypage.data.response.MemberProfileResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MyPageService {

    private final MyPageProfileImageRepository profileImageRepository;
    private final FileUpload<ProfileImageEntity> fileUpload;
    private final InterestRepository interestRepository;
    private final MemberRepository memberRepository;
    private final MatchingSettingRepository matchingSettingRepository;
    private final MemberProfileEsService memberProfileEsService;

    @Transactional
    public void updateProfileImages(Long memberId, MultipartFile mainImage, List<MultipartFile> subImages) {

        List<ProfileImageEntity> existingImages = profileImageRepository.findByMemberId(memberId);

        // 대표 이미지
        if (mainImage != null && !mainImage.isEmpty()) {
            existingImages.stream()
                    .filter(img -> img.getRole() == ImageRole.MAIN)
                    .forEach(img -> {
                        String oldUrl = img.getUrl();
                        // DB 먼저
                        profileImageRepository.delete(img);
                        try {
                            fileUpload.delete(oldUrl);
                        } catch (Exception e) {
                            log.error("대표 이미지 파일 삭제 실패 (url: {})", oldUrl, e);
                        }
                    });

            // DB 저장
            ProfileImageEntity uploadedMain = fileUpload.upload(List.of(mainImage)).get(0);
            ProfileImageEntity saved = profileImageRepository.save(
                    ProfileImageEntity.of(uploadedMain, memberId, ImageRole.MAIN)
            );
            // ES 갱신
            if (saved.getRole() == ImageRole.MAIN) {
                EsProfileUpdateParam param = EsProfileUpdateParam.ofMainImageUrl(memberId, saved.getUrl());
                memberProfileEsService.updateEsProfile(param);
            }
        }


        // 서브 이미지
        if (subImages != null) {
            List<ProfileImageEntity> currentSubs = existingImages.stream()
                    .filter(img -> img.getRole() == ImageRole.SUB)
                    .toList();

            List<String> updatedSubImageUrls = new ArrayList<>();

            for (int i = 0; i < subImages.size(); i++) {
                MultipartFile subFile = subImages.get(i);
                boolean hasNew = subFile != null && !subFile.isEmpty();
                boolean hasOld = i < currentSubs.size();

                if (hasNew) {
                    if (hasOld) {
                        String oldUrl = currentSubs.get(i).getUrl();
                        // DB 먼저
                        profileImageRepository.delete(currentSubs.get(i));
                        // 파일 나중에
                        try {
                            fileUpload.delete(oldUrl);
                        } catch (Exception e) {
                            log.error("서브 이미지 파일 삭제 실패 (url: {})", oldUrl, e);
                        }
                    }

                    ProfileImageEntity uploaded = fileUpload.upload(List.of(subFile)).get(0);
                    ProfileImageEntity saved = profileImageRepository.save(ProfileImageEntity.builder()
                            .memberId(memberId)
                            .url(uploaded.getUrl())
                            .type(uploaded.getType())
                            .role(ImageRole.SUB)
                            .build());

                    updatedSubImageUrls.add(saved.getUrl());
                } else if (hasOld) {
                    updatedSubImageUrls.add(currentSubs.get(i).getUrl());
                }
            }
            // ES 갱신
            if (!updatedSubImageUrls.isEmpty()) {
                EsProfileUpdateParam param = EsProfileUpdateParam.ofSubImages(memberId, updatedSubImageUrls);
                memberProfileEsService.updateEsProfile(param);
            }
        }
    }

    @Transactional
    public void deleteProfileImage(String imageUrl) {
        ProfileImageEntity image = profileImageRepository.findByUrl(imageUrl)
                .orElseThrow(() -> new IllegalArgumentException("이미지를 찾을 수 없습니다."));

        // 1) DB 삭제 먼저
        profileImageRepository.delete(image);

        // 2) 파일 삭제 (롤백 불가 자원 → 예외는 로깅)
        try {
            fileUpload.delete(imageUrl);
        } catch (Exception e) {
            log.error("파일 삭제 실패 (url: {}) - DB는 이미 삭제", imageUrl, e);
        }
    }

    public List<String> getInterests(Long memberId) {
        return interestRepository.findByMemberId(memberId).stream()
                .map(InterestEntity::getTag)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateInterests(Long memberId, List<String> interests) {
        // 기존 관심사 삭제
        interestRepository.deleteByMemberId(memberId);

        // 새 관심사 저장
        List<InterestEntity> newEntities = interests.stream()
                .map(tag -> new InterestEntity(tag, memberId))
                .toList();

        List<InterestEntity> interestEntities = interestRepository.saveAll(newEntities);
        interestRepository.flush();
        // ES 갱신
        EsProfileUpdateParam param = EsProfileUpdateParam.ofInterests(memberId, interestEntities);

        System.out.println("ES 전달 interests: " + param.getInterestsOpt());
        try {
        memberProfileEsService.updateEsProfile(param);
        } catch (Exception e) {
            log.error("ES 저장 중 예외 발생", e);
        }
    }

    @Transactional
    public MemberProfileResponse getMemberProfile(Long memberId) {
        MemberEntity member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("회원 없음"));
        return MemberProfileResponse.from(member);
    }


    public MatchingSettingResponse getMatchingSetting(Long memberId) {
        return matchingSettingRepository.findByMemberId(memberId)
                .map(entity -> new MatchingSettingResponse(
                        entity.isRomanceMatching(),
                        entity.isFriendMatching()
                ))
                // 기본값(없으면 false/false 등 정책에 맞게)
                .orElseGet(() -> new MatchingSettingResponse(false, false));
    }

    @Transactional
    public void updateMatchingSetting(Long memberId, boolean romance, boolean friend) {
        matchingSettingRepository.findByMemberId(memberId)
                .ifPresentOrElse(existing -> {
                    existing.update(romance, friend);
                }, () -> {
                    MemberEntity member = memberRepository.findById(memberId)
                            .orElseThrow(() -> new RuntimeException("회원 없음"));
                    MatchingSettingEntity newSetting = MatchingSettingEntity.of(member, romance, friend);
                    matchingSettingRepository.save(newSetting);
                });
    }

}


