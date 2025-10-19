package heart_link.presentation.member.data.response;

import heart_link.application.member.enums.Gender;
import heart_link.application.member.enums.ProviderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class MemberProviderResponse {

    private String email;
    private Gender gender;
    private String name;
    private ProviderType providerType;
    private String birthday;
    private int age;

    public static MemberProviderResponse of(String email, Gender gender, String name, ProviderType providerType, String birthday, int age) {
        return new MemberProviderResponse(email, gender, name, providerType, birthday, age);
    }

}
