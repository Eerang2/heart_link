package heart_link.presentation.admin.data.response;

import heart_link.application.member.enums.Gender;
import heart_link.application.member.enums.MemberStatus;
import heart_link.application.member.enums.ProviderType;
import heart_link.application.member.repository.entity.MemberEntity;

public record AdminMemberResponse(
        Long id,
        String name,
        String email,
        Gender gender,
        int age,
        boolean openAge,
        ProviderType providerType,
        Gender lookingFor,
        String birth,
        MemberStatus status
) {
    public static AdminMemberResponse from(MemberEntity member) {
        return new AdminMemberResponse(
                member.getId(),
                member.getName(),
                member.getEmail(),
                member.getGender(),
                member.getAge(),
                member.getOpenAge(),
                member.getProviderType(),
                member.getLookingFor(),
                member.getBirth(),
                member.getStatus()
        );
    }
}
