package heart_link.presentation.mypage.data.response;

import heart_link.presentation.member.data.response.ProfileResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeartedMembersResponse {

    /**
     * 대상(상대) 회원 ID
     */
    private Long targetId;

    /**
     * 이름(닉네임)
     */
    private String name;

    /**
     * 나이(만 나이 기준 또는 서비스 규칙에 맞게)
     */
    private Integer age;

    /**
     * 지역/위치 정보 (예: "서울 마포구")
     */
    private String location;

    /**
     * 대표 이미지 URL
     */
    private String mainImage;


    public static HeartedMembersResponse of(
            ProfileResponse profileResponse
    ) {
        return HeartedMembersResponse.builder()
                .targetId(profileResponse.getMemberId())
                .name(profileResponse.getName())
                .age(profileResponse.getAge())
                .location(profileResponse.getCity() + " " + profileResponse.getDistrict())
                .mainImage(profileResponse.getImages().get(0).getUrl())
                .build();
    }

}
