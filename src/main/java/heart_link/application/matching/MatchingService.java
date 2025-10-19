package heart_link.application.matching;

import heart_link.application.es.data.MemberProfileDocument;
import heart_link.application.matching.enums.MatchStatus;
import heart_link.application.matching.enums.StrategyType;
import heart_link.application.matching.repository.MatchingHistoryRepository;
import heart_link.application.matching.repository.MatchingRepository;
import heart_link.application.matching.repository.entity.MatchingEntity;
import heart_link.application.matching.repository.entity.MatchingHistoryEntity;
import heart_link.application.matching.strategy.MatchingStrategy;
import heart_link.application.matching.strategy.MatchingStrategyFactory;
import heart_link.application.matching.strategy.data.MatchParam;
import heart_link.application.member.enums.Gender;
import heart_link.application.member.repository.MemberRepository;
import heart_link.presentation.matching.random.data.response.MatchingProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;


@Service
@RequiredArgsConstructor
public class MatchingService {


    private final MatchingStrategyFactory strategyFactory;
    private final MatchingHistoryRepository historyRepository;
    private final MemberRepository memberRepository;
    private final MatchingRepository matchingRepository;

    // 운영 파라미터(필요 시 yml로 분리)
    private static final int EXCLUDE_HISTORY_DAYS = 7;      // 최근 7일만 제외
    private static final int EXCLUDE_HISTORY_MAX = 500;     // 최근 500개까지만 제외 (성능 보호)
    private static final List<MatchStatus> EXCLUDE_MATCH_STATUSES =
            new ArrayList<>(EnumSet.of(MatchStatus.PENDING, MatchStatus.ACCEPTED));

    @Transactional(readOnly = true)
    public List<MatchingProfileResponse> getRandomProfiles(StrategyType strategyType, Long memberId, int page) {

        MatchingStrategy strategy = strategyFactory.getStrategy(strategyType);

        Gender lookingFor = memberRepository.findById(memberId)
                .orElseThrow(NullPointerException::new)
                .getLookingFor();

        // 1) 히스토리 컷 (최근 N일 + 최신순 M개)
        LocalDateTime cutoff = LocalDateTime.now().minusDays(EXCLUDE_HISTORY_DAYS);
        List<Long> excludedByHistory = historyRepository.findRecentMatchedIds(
                memberId, cutoff, PageRequest.of(0, EXCLUDE_HISTORY_MAX));

        // 2) 진행중/유의미 상태의 매칭들 제외
        List<Long> iRequested = matchingRepository.findTargetsICurrentlyRequestedWithStatuses(
                memberId, EXCLUDE_MATCH_STATUSES);
        List<Long> requestedMe = matchingRepository.findUsersRequestedMeWithStatuses(
                memberId, EXCLUDE_MATCH_STATUSES);

        // 3) 자기 자신도 제외
        List<Long> excludeIds = new ArrayList<>(1 + excludedByHistory.size()
                + iRequested.size() + requestedMe.size());
        excludeIds.add(memberId);
        excludeIds.addAll(excludedByHistory);
        excludeIds.addAll(iRequested);
        excludeIds.addAll(requestedMe);

        // 4) 중복 제거
        excludeIds = excludeIds.stream().distinct().toList();

        MatchParam matchParam = MatchParam.ofRandom(memberId, lookingFor, page, excludeIds);

        List<MemberProfileDocument> matched = strategy.matchProfiles(matchParam);

        return matched.stream().map(MatchingProfileResponse::of).toList();
    }

    @Transactional
    public void requestChatting(Long currentId, Long targetId) {
        if (matchingRepository.existsByCurrentIdAndTargetId(currentId, targetId) ||
                matchingRepository.existsByCurrentIdAndTargetId(targetId, currentId)) {
            throw new IllegalArgumentException("채팅이 이미 존재합니다.");
        }
        MatchingEntity matchingEntity = MatchingEntity.ofRequest(currentId, targetId);
        matchingRepository.save(matchingEntity);
    }

    @Transactional
    public void saveBulk(Long currentId, List<Long> targetIds) {
        List<MatchingHistoryEntity> list = targetIds.stream()
                .distinct()
                .map(tid -> MatchingHistoryEntity.of(currentId, tid))
                .toList();
        historyRepository.saveAll(list);
    }


}
