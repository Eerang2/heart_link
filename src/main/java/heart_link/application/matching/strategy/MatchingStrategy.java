package heart_link.application.matching.strategy;

import heart_link.application.es.data.MemberProfileDocument;
import heart_link.application.matching.strategy.data.MatchParam;

import java.util.List;

/**
 * 다양한 매칭 전략(RANDOM, LOCATION 등)을 위한 전략 패턴의 핵심 인터페이스입니다.
 * <p>
 * 각 구현체는 {@link MatchParam}에 담긴 사용자 정보 및 조건을 바탕으로
 * Elasticsearch 등에서 조건에 맞는 상대 프로필을 조회하여 반환합니다.
 * <p>
 * 이 인터페이스를 통해 매칭 전략 간의 결합도를 낮추고,
 * 새로운 전략을 손쉽게 추가하거나 기존 전략을 수정할 수 있습니다.
 * <p>
 * 예시 구현체:
 * - RandomMatchingStrategy: 무작위 매칭
 * - LocationMatchingStrategy: 위치 기반 매칭
 */
public interface MatchingStrategy {
    List<MemberProfileDocument> matchProfiles(MatchParam matchParam);

}
