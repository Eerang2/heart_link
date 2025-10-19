package heart_link.application.member.service;

import heart_link.application.es.data.MemberSignedUpEvent;
import heart_link.application.exceptions.auth.InvalidInterestException;
import heart_link.application.exceptions.auth.InvalidProfileImageException;
import heart_link.application.exceptions.auth.UserNotFoundException;
import heart_link.application.exceptions.enums.ErrorCode;
import heart_link.application.exceptions.jwt.ExpiredRefreshTokenException;
import heart_link.application.member.enums.ImageRole;
import heart_link.application.member.enums.TermsType;
import heart_link.application.member.repository.*;
import heart_link.application.member.repository.entity.*;
import heart_link.application.mypage.repository.MatchingSettingRepository;
import heart_link.application.mypage.repository.entity.MatchingSettingEntity;
import heart_link.infrastructure.provider.JwtProvider;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.infrastructure.util.data.TokensResponseDTO;
import heart_link.presentation.member.data.request.MemberSignUpRequest;
import heart_link.presentation.member.data.response.ProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final MemberRepository memberRepository;
    private final ProfileImageRepository profileImageRepository;
    private final InterestRepository interestRepository;
    private final TermsAgreementRepository termsAgreementRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final BlackListRepository blackListRepository;
    private final JwtProvider jwtProvider;
    private final TokenService tokenService;
    private final JwtUtil jwtUtil;
    private final MatchingSettingRepository matchingSettingRepository;
    private final MemberLocationRepository memberLocationRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final MemberProfileRepositoryCustom memberProfileRepository;


    @Transactional
    public MemberEntity signup(List<ProfileImageEntity> imageUrls, MemberSignUpRequest request) {

        // 1. 회원 저장
        MemberEntity member = createAndSaveMember(request);

        // 2. 위치 동의 여부에 따라 위치 저장
        MemberLocationEntity location = null;
        if (Boolean.TRUE.equals(request.getAgreements().get(TermsType.LOCATION))) {
            location = createAndSaveLocation(request, member.getId());
        }

        // 3. 매칭 기본 설정 저장
        matchingSettingRepository.save(MatchingSettingEntity.of(member, true, true));

        // 4. 이미지 저장 및 대표 이미지 추출
        List<ProfileImageEntity> savedImages = saveProfileImagesAndGetMainUrl(imageUrls, member.getId());

        // 5. 관심사 저장 및 변환
        List<String> interestTags = saveAndExtractInterestTags(request.getInterests(), member.getId());

        // 6. 약관 동의 저장
        saveTermsAgreements(request.getAgreements(), member.getId());

        // 7. ES 문서 저장 (여기에서 ES repository에 저장해야 완성됨)
        // location 은 null 가능
        eventPublisher.publishEvent(new MemberSignedUpEvent(member, interestTags, location, savedImages));

        return member;
    }

    @Transactional
    public void logout(TokensResponseDTO tokensDTO, Long memberId) {
        RefreshTokenEntity refreshTokenEntity = refreshTokenRepository
                .findByMemberIdAndRefreshToken(memberId, tokensDTO.getRefreshToken())
                .orElseThrow(() -> new ExpiredRefreshTokenException(ErrorCode.EXPIRED_TOKEN));

        // 리프레시 토큰 블랙리스트에 추가, expiredAt 추가
        tokenService.addToBlacklist(refreshTokenEntity, tokensDTO.getAccessToken());

        // 리프레시 토큰 만료일 업데이트
        refreshTokenEntity.expiredAt();
    }

    @Transactional
    public TokensResponseDTO generateNewToken(String refreshToken) {
        if (refreshToken == null || !jwtUtil.validateRefreshToken(refreshToken)) {
            throw new ExpiredRefreshTokenException(ErrorCode.EXPIRED_TOKEN);
        }

        // refresh token 에서 memberId 추출
        Long memberId = jwtUtil.extractMemberId(refreshToken);
        MemberEntity userEntity = memberRepository.findById(memberId)
                .orElseThrow(() -> new UserNotFoundException(ErrorCode.USER_NOT_FOUND));

        // DB 에 저장되어있는 refresh 토큰과 일치하는지 여부 체크하고 refreshTokenId 추출
        RefreshTokenEntity refreshTokenEntity = refreshTokenRepository
                .findByMemberIdAndRefreshToken(memberId, refreshToken)
                .orElseThrow(() -> new ExpiredRefreshTokenException(ErrorCode.EXPIRED_TOKEN));

        // 블랙리스트에 등록된 토큰인지 확인
        boolean isBlacklisted = blackListRepository.existsByRefreshTokenId(refreshTokenEntity.getId());
        if (isBlacklisted) {
            throw new ExpiredRefreshTokenException(ErrorCode.EXPIRED_TOKEN);
        }

        return jwtProvider.generateToken(userEntity);
    }

    @Transactional
    public ProfileResponse getModalProfile(Long memberId) {
        return memberProfileRepository.getUserModalProfile(memberId);
    }

    private MemberEntity createAndSaveMember(MemberSignUpRequest request) {
        return memberRepository.save(new MemberEntity().
                toEntity(request));
    }

    private MemberLocationEntity createAndSaveLocation(MemberSignUpRequest request, Long memberId) {
        return memberLocationRepository.save(MemberLocationEntity.of(request, memberId));
    }

    private List<ProfileImageEntity> saveProfileImagesAndGetMainUrl(List<ProfileImageEntity> imageUrls, Long memberId) {
        return profileImageRepository.saveAll(processProfileImages(imageUrls, memberId));

    }

    private List<String> saveAndExtractInterestTags(List<String> interests, Long memberId) {
        return interestRepository.saveAll(processInterests(interests, memberId)).stream()
                .map(InterestEntity::getTag)
                .toList();
    }

    private void saveTermsAgreements(Map<TermsType, Boolean> agreements, Long memberId) {
        List<TermsAgreementEntity> saved = processTermsAgreements(agreements, memberId);
        termsAgreementRepository.saveAll(saved);
    }

    // 프로필 이미지 검사후 List<ProfileImageEntity>에 데이터 저장
    private List<ProfileImageEntity> processProfileImages(List<ProfileImageEntity> rawImages, Long memberId) {
        if (rawImages == null || rawImages.isEmpty()) {
            throw new InvalidProfileImageException(ErrorCode.MISSING_REQUIRED_FIELDS);
        } else if (rawImages.size() > 3) {
            throw new InvalidProfileImageException(ErrorCode.VALID_IMAGE_COUNT);
        }

        return IntStream.range(0, rawImages.size())
                .mapToObj(i -> {
                    ProfileImageEntity raw = rawImages.get(i);
                    ImageRole role = (i == 0) ? ImageRole.MAIN : ImageRole.SUB;
                    return ProfileImageEntity.of(raw, memberId, role);
                })
                .toList();
    }

    // 괸심사 검사후 List<InterestEntity>에 데이터 저장
    private List<InterestEntity> processInterests(List<String> interests, Long memberId) {
        if (interests == null || interests.isEmpty()) {
            throw new InvalidInterestException(ErrorCode.MISSING_REQUIRED_FIELDS);
        } else if (interests.size() > 6) {
            throw new InvalidInterestException(ErrorCode.INVALID_REQUEST_BODY);
        }
        return interests.stream()
                .map(interest -> InterestEntity.of(interest, memberId))
                .toList();
    }

    public Optional<MemberEntity> findByEmail(String email) {
        return memberRepository.findByEmail(email);
    }

    public Optional<MemberEntity> findById(Long memberId) {
        return memberRepository.findById(memberId);
    }


    private List<TermsAgreementEntity> processTermsAgreements(Map<TermsType, Boolean> agreements, Long memberId) {
        List<TermsAgreementEntity> list = new ArrayList<>();
        for (Map.Entry<TermsType, Boolean> entry : agreements.entrySet()) {
            TermsType type = entry.getKey();
            Boolean agreed = entry.getValue();

            TermsAgreementEntity agreement = TermsAgreementEntity.builder()
                    .termsType(type)
                    .agree(agreed)
                    .required(isRequired(type))
                    .agreedAt(agreed ? LocalDateTime.now() : null)
                    .memberId(memberId)
                    .build();
            list.add(agreement);
        }
        return list;
    }

    private boolean isRequired(TermsType type) {
        return type != TermsType.MARKETING;
    }

}
