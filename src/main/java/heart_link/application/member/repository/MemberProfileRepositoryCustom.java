package heart_link.application.member.repository;

import heart_link.presentation.member.data.response.ProfileResponse;

public interface MemberProfileRepositoryCustom {
    ProfileResponse getUserModalProfile(Long memberId);
}
