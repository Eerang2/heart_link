package heart_link.presentation.mypage.data.response;

import heart_link.application.member.enums.Gender;
import heart_link.application.member.enums.ProviderType;
import heart_link.application.member.repository.entity.MemberEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MemberProfileResponse {

    private String email;
    private Gender gender;
    private String name;
    private ProviderType providerType;
    private String birthday;
    private Gender lookingForGender;
    private int age;

    public static MemberProfileResponse from(MemberEntity member) {
        return new MemberProfileResponse(
                member.getEmail(),
                member.getGender(),
                member.getName(),
                member.getProviderType(),
                member.getBirth(),
                member.getLookingFor(),
                member.getAge()
        );
    }
}
