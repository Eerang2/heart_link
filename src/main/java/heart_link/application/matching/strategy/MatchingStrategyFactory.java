package heart_link.application.matching.strategy;


import heart_link.application.matching.enums.StrategyType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;


/**
 * 매칭 전략을 선택해주는 팩토리 클래스.
 * <p>
 * StrategyType(Enum)의 값에 따라 적절한 MatchingStrategy 구현체를 반환함.
 * 스프링이 Map<String, MatchingStrategy> 형태로 모든 구현체를 자동 주입해주므로,
 * 각 전략의 클래스명(@Component 포함)은 StrategyType.name()과 일치해야 함.
 * <p>
 * 예:
 * - StrategyType.RANDOM → "RANDOM" 이름의 전략 빈 사용
 * - StrategyType.LOCATION → "LOCATION" 이름의 전략 빈 사용
 * <p>
 * 만약 일치하는 전략이 없으면 기본적으로 "RANDOM" 전략을 반환함.
 */
@Component
@RequiredArgsConstructor
public class MatchingStrategyFactory {

    private final Map<String, MatchingStrategy> strategyMap;

    public MatchingStrategy getStrategy(StrategyType type) {
        return strategyMap.getOrDefault(type.name(), strategyMap.get("RANDOM"));
    }
}
