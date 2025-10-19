package heart_link.application.member.service;

import heart_link.application.exceptions.auth.InvalidDataException;
import heart_link.application.exceptions.enums.ErrorCode;
import heart_link.application.member.repository.HeartRepository;
import heart_link.application.member.repository.entity.HeartEntity;
import heart_link.application.member.repository.impl.MemberProfileRepositoryImpl;
import heart_link.presentation.mypage.data.response.HeartedMembersResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HeartService {

    private final HeartRepository heartRepository;
    private final MemberProfileRepositoryImpl memberProfileRepository;

    @Transactional
    public void heartMember(HeartEntity entity) {
        if (heartRepository.findByMemberIdAndTargetId(entity.getMemberId(), entity.getTargetId()).isPresent()) {
            throw new InvalidDataException(ErrorCode.INVALID_REQUEST_BODY);
        }
        heartRepository.save(entity);
    }

    @Transactional
    public void unHeartMember(HeartEntity entity) {
        Optional<HeartEntity> byMemberIdAndTargetId = heartRepository.findByMemberIdAndTargetId(entity.getMemberId(), entity.getTargetId());
        if (byMemberIdAndTargetId.isEmpty()) {
            throw new InvalidDataException(ErrorCode.INVALID_REQUEST_BODY);
        }
        heartRepository.delete(byMemberIdAndTargetId.get());
    }

    public List<HeartedMembersResponse> getHeartedMembers(Long memberId) {
        return heartRepository.findAllByMemberId(memberId).stream()
                .map(HeartEntity::getTargetId)
                .map(memberProfileRepository::getUserModalProfile) // targetId로 바로 프로필 조회
                .filter(Objects::nonNull)
                .map(HeartedMembersResponse::of)
                .toList();
    }
}
