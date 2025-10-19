package heart_link.presentation.mypage.api;

import heart_link.application.member.repository.entity.ProfileImageEntity;
import heart_link.application.member.service.HeartService;
import heart_link.application.mypage.repository.MyPageProfileImageRepository;
import heart_link.application.mypage.service.MyPageService;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.presentation.mypage.data.request.InterestUpdateRequest;
import heart_link.presentation.mypage.data.request.MatchingSettingRequest;
import heart_link.presentation.mypage.data.response.HeartedMembersResponse;
import heart_link.presentation.mypage.data.response.InterestResponse;
import heart_link.presentation.mypage.data.response.MemberProfileResponse;
import heart_link.presentation.mypage.data.response.ProfileImageResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/on/mypage")
public class MyPageRestController {

    private final MyPageService myPageService;
    private final MyPageProfileImageRepository profileImageRepository;
    private final JwtUtil jwtUtil;
    private final HeartService heartService;

    // 프로필 이미지 조회
    @GetMapping("/profile-images")
    public ResponseEntity<List<ProfileImageResponse>> getProfileImages(HttpServletRequest request) {
        String token = jwtUtil.extractAccessToken(request);
        Long memberId = jwtUtil.extractMemberId(token);

        List<ProfileImageEntity> images = profileImageRepository.findByMemberId(memberId);

        List<ProfileImageResponse> response = images.stream()
                .map(ProfileImageResponse::from)
                .toList();

        return ResponseEntity.ok(response);
    }

    // 프로필 이미지 수정
    @PostMapping("/profile-images")
    public ResponseEntity<Void> updateProfileImages(
            HttpServletRequest request,
            @RequestPart(value = "mainImage", required = false) MultipartFile mainImage,
            @RequestPart(value = "subImages", required = false) List<MultipartFile> subImages
    ) {
        String token = jwtUtil.extractAccessToken(request);
        Long memberId = jwtUtil.extractMemberId(token);

        myPageService.updateProfileImages(memberId, mainImage, subImages);
        return ResponseEntity.ok().build();
    }

    // 프로필 이미지 삭제
    @DeleteMapping("/profile-images")
    public ResponseEntity<Void> deleteImage(@RequestParam("url") String url) {
        myPageService.deleteProfileImage(url);
        return ResponseEntity.ok().build();
    }

    // 관심사 조회 (GET)
    @GetMapping("/interests")
    public ResponseEntity<InterestResponse> getInterests(HttpServletRequest request) {
        String token = jwtUtil.extractAccessToken(request);
        Long memberId = jwtUtil.extractMemberId(token);

        List<String> interests = myPageService.getInterests(memberId);
        return ResponseEntity.ok(new InterestResponse(interests));
    }

    // 관심사 수정 (PUT)
    @PutMapping("/interests")
    public ResponseEntity<Void> updateInterests(
            HttpServletRequest request,
            @RequestBody InterestUpdateRequest requestDto
    ) {
        String token = jwtUtil.extractAccessToken(request);
        Long memberId = jwtUtil.extractMemberId(token);

        myPageService.updateInterests(memberId, requestDto.getInterests());
        return ResponseEntity.ok().build();
    }

    // 프로필 정보 조회
    @GetMapping("/profile")
    public ResponseEntity<MemberProfileResponse> getMemberProfile(HttpServletRequest request) {
        String token = jwtUtil.extractAccessToken(request);
        Long memberId = jwtUtil.extractMemberId(token);

        MemberProfileResponse response = myPageService.getMemberProfile(memberId);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/matching-settings")
    public ResponseEntity<?> getMatchingSettings(HttpServletRequest request) {
        String token = jwtUtil.extractAccessToken(request);
        Long memberId = jwtUtil.extractMemberId(token);

        return ResponseEntity.ok(myPageService.getMatchingSetting(memberId));
    }

    @PutMapping("/matching-settings")
    public ResponseEntity<Void> updateMatchingSettings(
            HttpServletRequest request,
            @RequestBody MatchingSettingRequest requestDto
    ) {
        String token = jwtUtil.extractAccessToken(request);
        Long memberId = jwtUtil.extractMemberId(token);

        myPageService.updateMatchingSetting(memberId, requestDto.isRomanceMatching(), requestDto.isFriendMatching());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/on/mypage/likes")
    public ResponseEntity<List<HeartedMembersResponse>> getHeartedMembers(HttpServletRequest request) {
        Long memberId = jwtUtil.getMemberId(request);

        return ResponseEntity.ok(heartService.getHeartedMembers(memberId));
    }
}
