package heart_link.application.matching;

import heart_link.application.matching.enums.StrategyType;
import heart_link.application.matching.repository.MatchingHistoryRepository;
import heart_link.application.matching.repository.entity.MatchingHistoryEntity;
import heart_link.application.member.enums.Gender;
import heart_link.presentation.matching.random.data.response.MatchingProfileResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@SpringBootTest
@Transactional
class MatchingServiceTest {

    @Autowired
    private MatchingService matchingService;

    @Autowired
    private MatchingHistoryRepository matchingHistoryRepository;


    @Test
    void testRandomMatchingProfiles() {
        Long currentUserId = 1L;  // 테스트용 유저 ID
        Gender lookingFor = Gender.M;
        int page = 0;

        List<MatchingProfileResponse> profiles = matchingService.getRandomProfiles(StrategyType.RANDOM, currentUserId, page);

        profiles.forEach(profile -> {
            System.out.println("Matched Profile: " + profile);
        });

        Assertions.assertFalse(profiles.isEmpty(), "Profiles should not be empty when there is data");
    }

    @Test
    void testRandomMatchingProfiles_andSaveHistory() {
        // given
        Long currentUserId = 999L;  // 테스트용 userId
        Gender lookingFor = Gender.M;
        int page = 0;

        // when
        List<MatchingProfileResponse> profiles = matchingService.getRandomProfiles(StrategyType.RANDOM, currentUserId, page);

        // then
        System.out.println("Matched profiles size: " + profiles.size());
        profiles.forEach(profile -> {
            System.out.println("Matched Profile: " + profile);
        });

        // 히스토리 조회 (Entity 기준 조회 — 기존 MatchingHistoryRepository에 메서드 추가 필요)
        List<MatchingHistoryEntity> historyList = matchingHistoryRepository.findByRequesterId(currentUserId);

        System.out.println("Matching History size: " + historyList.size());
        historyList.forEach(history -> {
            System.out.println("History: requesterId=" + history.getMatchedId() + ", matchedId=" + history.getMatchedId());
        });

        // Assertion
        Assertions.assertEquals(profiles.size(), historyList.size(), "히스토리 저장 개수는 매칭된 개수와 동일해야 함");
    }

    @Test
    void testDuplicateMatchingPrevention() {
        Long currentUserId = 999L;
        Gender lookingFor = Gender.M;
        int page = 0;

        // 첫 번째 매칭 요청 → 히스토리 저장됨
        List<MatchingProfileResponse> firstProfiles = matchingService.getRandomProfiles(StrategyType.RANDOM, currentUserId, page);

        // 두 번째 매칭 요청 → 이전에 매칭된 유저 제외됨 → 중복 방지 확인
        List<MatchingProfileResponse> secondProfiles = matchingService.getRandomProfiles(StrategyType.RANDOM, currentUserId, page);

        // 이전 매칭된 memberId 들 가져오기
        List<Long> firstMatchedIds = firstProfiles.stream().map(MatchingProfileResponse::getMemberId).toList();
        List<Long> secondMatchedIds = secondProfiles.stream().map(MatchingProfileResponse::getMemberId).toList();

        // 중복 없음을 검증
        secondMatchedIds.forEach(id -> {
            System.out.println("Matched Profile: " + id);
            System.out.println("Matched Profile: " + firstMatchedIds);
            Assertions.assertFalse(firstMatchedIds.contains(id), "중복된 매칭이 발생하면 안됨");
        });
    }

    @Test
    void test1() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String a = encoder.encode("1234");
        System.out.println("=========> " + a);
    }


}