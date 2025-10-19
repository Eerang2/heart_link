package heart_link.application.matching.repository;


import heart_link.application.es.data.MemberProfileDocument;
import heart_link.application.member.enums.Gender;

import java.util.List;


/**
 * Elasticsearch 복잡 쿼리를 위한 사용자 정의 인터페이스.
 * 랜덤 추천, 조건 필터링 등 기본 CRUD 외의 기능을 정의함.
 */
public interface MemberProfileEsCustomRepository {

    // 단일 excludeId → 리스트 excludeIds
    List<MemberProfileDocument> searchRandomProfiles(
            Gender lookingFor, List<Long> excludeIds, int page, long pageSize, long seed
    );

}
