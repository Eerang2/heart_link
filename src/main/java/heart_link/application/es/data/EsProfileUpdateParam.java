package heart_link.application.es.data;

import heart_link.application.member.repository.entity.InterestEntity;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.entity.MemberLocationEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Optional;


/**
 * ElasticSearch 에 저장된 MemberProfileDocument 를 업데이트하거나 등록할 때
 * 필요한 데이터를 전달하기 위한 DTO 클래스입니다.
 * <p>
 * 각 필드는 Optional 로 감싸져 있어, 어떤 항목만 업데이트할지 선택적으로 지정할 수 있습니다.
 * 예: 관심사만 바꾸고 싶을 경우, 나머지는 Optional.empty()로 전달
 * <p>
 * ➤ 사용 목적
 * - 특정 회원의 ES 프로필 문서 일부 필드만 수정하고 싶을 때 사용
 * - 비어 있는 필드는 기존 값 유지 (partial update 로직 구현에 유용)
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EsProfileUpdateParam {

    private Long memberId;

    private Optional<MemberEntity> memberOpt;
    private Optional<String> mainImageUrlOpt;
    private Optional<List<String>> subImageUrlsOpt;
    private Optional<List<String>> interestsOpt;
    private Optional<MemberLocationEntity> locationOpt;


    // 관심사 업데이트 메소드
    public static EsProfileUpdateParam ofInterests(Long memberId, List<InterestEntity> interestEntities) {
        List<String> tags = interestEntities.stream()
                .map(InterestEntity::getTag)
                .toList();

        return EsProfileUpdateParam.builder()
                .memberId(memberId)
                .memberOpt(Optional.empty())
                .interestsOpt(Optional.of(tags))
                .mainImageUrlOpt(Optional.empty())
                .subImageUrlsOpt(Optional.empty()) // 빠져있어서 관심사 업데이트 안됬었음
                .locationOpt(Optional.empty())
                .build();
    }

    // 메인이미지 업데이트 메소드
    public static EsProfileUpdateParam ofMainImageUrl(Long memberId, String mainImageUrl) {
        return EsProfileUpdateParam.builder()
                .memberId(memberId)
                .memberOpt(Optional.empty())
                .mainImageUrlOpt(Optional.ofNullable(mainImageUrl))
                .subImageUrlsOpt(Optional.empty())
                .interestsOpt(Optional.empty())
                .locationOpt(Optional.empty())
                .build();
    }

    // 서브이미지 업데이트 메소드
    public static EsProfileUpdateParam ofSubImages(Long memberId, List<String> subImageUrls) {
        return EsProfileUpdateParam.builder()
                .memberId(memberId)
                .subImageUrlsOpt(Optional.of(subImageUrls))
                .memberOpt(Optional.empty())
                .mainImageUrlOpt(Optional.empty())
                .interestsOpt(Optional.empty())
                .locationOpt(Optional.empty())
                .build();
    }
}
