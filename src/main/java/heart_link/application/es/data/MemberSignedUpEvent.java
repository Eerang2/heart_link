package heart_link.application.es.data;

import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.entity.MemberLocationEntity;
import heart_link.application.member.repository.entity.ProfileImageEntity;

import java.util.List;

public record MemberSignedUpEvent(
        MemberEntity member,
        List<String> interestTags,
        MemberLocationEntity location,
        List<ProfileImageEntity> savedImages
) {
}