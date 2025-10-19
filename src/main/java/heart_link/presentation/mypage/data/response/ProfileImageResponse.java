package heart_link.presentation.mypage.data.response;

import heart_link.application.member.enums.ImageRole;
import heart_link.application.member.enums.ImageType;
import heart_link.application.member.repository.entity.ProfileImageEntity;
import lombok.Builder;

@Builder
public record ProfileImageResponse(
        String url,
        ImageRole role,
        ImageType type
) {
    public static ProfileImageResponse from(ProfileImageEntity entity) {
        return ProfileImageResponse.builder()
                .url(entity.getUrl())
                .role(entity.getRole())
                .type(entity.getType())
                .build();
    }
}
