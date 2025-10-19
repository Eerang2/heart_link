package heart_link.application.matching.repository;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import heart_link.application.es.data.MemberProfileDocument;
import heart_link.application.member.enums.Gender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class MemberProfileEsCustomRepositoryImpl implements MemberProfileEsCustomRepository {

    private final ElasticsearchOperations elasticsearchOperations;
    // 운영 안전권장: 너무 크게 잡지 말 것 (ES 기본 10k 제한 등 고려)
    private static final int TERMS_CHUNK_SIZE = 1_000;

    @Override
    public List<MemberProfileDocument> searchRandomProfiles(
            Gender lookingFor,
            List<Long> excludeIds,
            int page,
            long pageSize,
            long seed
    ) {
        List<Long> safeExclude = excludeIds == null ? Collections.emptyList() : excludeIds;

        // chunking: 1000개씩 terms should 묶음
        List<Query> chunkedShoulds = new ArrayList<>();
        if (!safeExclude.isEmpty()) {
            for (int i = 0; i < safeExclude.size(); i += TERMS_CHUNK_SIZE) {
                List<Long> subList = safeExclude.subList(i, Math.min(i + TERMS_CHUNK_SIZE, safeExclude.size()));
                List<FieldValue> values = subList.stream().map(FieldValue::of).toList();

                Query terms = Query.of(q -> q.terms(t -> t
                        .field("memberId") // ⚠️ ES 매핑 필드명 확인 (MemberProfileDocument의 field 이름과 일치해야 함)
                        .terms(v -> v.value(values))
                ));
                chunkedShoulds.add(terms);
            }
        }

        BoolQuery boolQuery = BoolQuery.of(b -> {
            b.must(m -> m.match(mm -> mm.field("gender").query(lookingFor.toString())));
            if (!chunkedShoulds.isEmpty()) {
                b.mustNot(mn -> mn.bool(bb -> bb
                        .should(chunkedShoulds)
                        .minimumShouldMatch("1")
                ));
            }
            return b;
        });

        // 재현 가능한 랜덤: function_score.random_score(seed)
//        Query query = Query.of(q -> q.functionScore(fs -> fs
//                .query(q2 -> q2.bool(boolQuery))
//                .randomScore(rs -> rs.seed(String.valueOf(seed)))
//        ));
        // 랜덤 정렬 (script_score). 필요 시 random_score(seed)로 교체 가능
        Query query = Query.of(q -> q.scriptScore(ss -> ss
                .query(q2 -> q2.bool(boolQuery))
                .script(s -> s.source("Math.random()"))
        ));

        NativeQuery searchQuery = NativeQuery.builder()
                .withQuery(query)
                .withPageable(PageRequest.of(page, Math.toIntExact(pageSize)))
                .build();

        SearchHits<MemberProfileDocument> hits =
                elasticsearchOperations.search(searchQuery, MemberProfileDocument.class);

        if (hits.getTotalHits() == 0) {
            log.info("[ES] No members found. gender={}, exclude={}, page={}", lookingFor, safeExclude.size(), page);
            return List.of();
        }
        return hits.stream().map(SearchHit::getContent).toList();
    }
}




