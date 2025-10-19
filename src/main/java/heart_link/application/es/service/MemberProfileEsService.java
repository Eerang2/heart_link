package heart_link.application.es.service;

import heart_link.application.es.data.EsProfileUpdateParam;
import heart_link.application.es.data.MemberProfileDocument;
import heart_link.application.matching.repository.MemberProfileEsRepository;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.entity.MemberLocationEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * Elasticsearch 에 저장된 MemberProfileDocument 를 갱신(업데이트)하는 역할의 서비스 클래스.
 * 회원의 일부 정보(관심사, 이미지, 위치 등)만 변경할 수 있도록 유연하게 설계됨.
 * <p>
 * ➤ 주요 기능
 * - 기존 ES 문서 조회
 * - 주어진 변경 파라미터(EsProfileUpdateParam)를 바탕으로 변경 사항 추출
 * - 기존 데이터와 병합하여 새 Document 생성
 * - ElasticSearch 에 저장 (덮어쓰기 방식)
 */
@Service
@RequiredArgsConstructor
public class MemberProfileEsService {

    private final MemberProfileEsRepository memberProfileEsRepository;


    // EsProfileUpdateParam 에 있는 Optional 변수 기반으로 업데이트 해야되는 내용만 업데이트하고 나머지는 유지
    public void updateEsProfile(EsProfileUpdateParam param) {
        Long memberId = param.getMemberId();

        MemberProfileDocument existing = memberProfileEsRepository.findById(memberId)
                .orElseThrow(() -> new IllegalStateException("ES 문서가 존재하지 않습니다."));

        MemberEntity member = param.getMemberOpt().orElse(null);
        List<String> interests = param.getInterestsOpt().orElse(null);
        String mainImageUrl = param.getMainImageUrlOpt().orElse(null);
        List<String> subImageUrls = param.getSubImageUrlsOpt().orElse(null);
        MemberLocationEntity location = param.getLocationOpt().orElse(null);

        MemberProfileDocument updated = MemberProfileDocument.merge(
                existing, member, interests, location, mainImageUrl, subImageUrls
        );
        memberProfileEsRepository.save(updated);
    }
}
