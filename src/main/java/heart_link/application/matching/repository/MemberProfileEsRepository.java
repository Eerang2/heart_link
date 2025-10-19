package heart_link.application.matching.repository;

import heart_link.application.es.data.MemberProfileDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;


/**
 * Elasticsearch 기본 CRUD + 사용자 정의 쿼리를 포함하는 Repository.
 * Spring Data Elasticsearch의 기능을 활용하여 MemberProfileDocument에 접근함.
 */
@Repository
public interface MemberProfileEsRepository
        extends ElasticsearchRepository<MemberProfileDocument, Long>,
        MemberProfileEsCustomRepository {

    // 기본 CRUD 제공 (findById, save 등)
    // 랜덤 매칭 등 복잡 쿼리는 CustomRepository 에서 직접 구현
}
