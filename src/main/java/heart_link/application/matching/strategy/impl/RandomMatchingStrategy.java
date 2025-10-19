package heart_link.application.matching.strategy.impl;


import heart_link.application.es.data.MemberProfileDocument;
import heart_link.application.matching.repository.MemberProfileEsRepository;
import heart_link.application.matching.strategy.MatchingStrategy;
import heart_link.application.matching.strategy.data.MatchParam;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("RANDOM")
@RequiredArgsConstructor
public class RandomMatchingStrategy implements MatchingStrategy {

    private final MemberProfileEsRepository memberProfileEsRepository;

    // 운영 기본 페이지 사이즈 (필요 시 설정값으로 분리)
    private static final long PAGE_SIZE = 20;

    @Override
    public List<MemberProfileDocument> matchProfiles(MatchParam param) {
        // 유저별/페이지별 재현 가능 랜덤 시드 (충돌 완화 위해 소수 곱)
        long seed = (param.getCurrentId() == null ? 0L : param.getCurrentId()) * 1_000_003L
                + (long) param.getPage() * 97L
                + (long) param.getLookingFor().hashCode();

        return memberProfileEsRepository.searchRandomProfiles(
                param.getLookingFor(),
                param.getExcludeIds(),
                param.getPage(),
                PAGE_SIZE,
                seed
        );
    }

}
