package heart_link.presentation.matching.random.data.response;

import heart_link.application.es.data.MemberProfileDocument;
import lombok.Data;

import java.util.List;

@Data
public class MatchingProfileResponse {

    private Long memberId;
    private String name;
    private Integer age;
    private String location; // "시 구" 형식으로 조합된 위치 정보
    private List<String> interests; // 회원의 관심사 목록
    private String mainImageUrl; // 회원의 대표 프로필 이미지 URL
    private List<String> subImageUrl; // 회원의 대표 프로필 이미지 URL

    /**
     * MemberProfileDocument 객체를 MatchingProfileResponse로 변환하는 정적 팩토리 메서드.
     * Elasticsearch에서 가져온 원본 도큐먼트 데이터를 클라이언트 응답 형태로 가공합니다.
     *
     * @param document Elasticsearch에서 검색된 MemberProfileDocument 객체
     * @return 클라이언트에 응답할 MatchingProfileResponse 객체
     */
    public static MatchingProfileResponse of(MemberProfileDocument document) {
        MatchingProfileResponse response = new MatchingProfileResponse();
        response.setMemberId(document.memberId());
        response.setName(document.name());
        response.setAge(document.age());
        // city와 district 정보를 합쳐서 하나의 location 문자열로 만듭니다.
        // 예를 들어, "서울 강남구"와 같이 표시됩니다.
        response.setLocation(document.city() + " " + document.district());
        response.setInterests(document.interests());
        response.setMainImageUrl(document.mainImageUrl());
        response.setSubImageUrl(document.subImageUrl());
        return response;
    }
}
