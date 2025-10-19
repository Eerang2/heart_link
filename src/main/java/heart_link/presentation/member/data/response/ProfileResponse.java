package heart_link.presentation.member.data.response;

import heart_link.application.files.data.ImageDto;
import heart_link.application.member.repository.entity.InterestEntity;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.entity.MemberLocationEntity;
import heart_link.application.member.repository.entity.ProfileImageEntity;
import lombok.*;

import java.util.Comparator;
import java.util.List;


@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ProfileResponse {

    private Long memberId;
    private String name;
    private int age;
    private String city;
    private String district;
    private List<String> interests;    // ["등산","영화",...]
    private List<ImageDto> images;     // MAIN 우선 정렬

    public static ProfileResponse of(
            MemberEntity member,
            MemberLocationEntity location,
            List<ProfileImageEntity> imageEntities,
            List<InterestEntity> interestEntities
    ) {
        // 유효성: interests / images가 비어 있으면 예외
        if (imageEntities == null || imageEntities.isEmpty()) {
            throw new IllegalArgumentException("images must not be empty");
        }
        if (interestEntities == null || interestEntities.isEmpty()) {
            throw new IllegalArgumentException("interests must not be empty");
        }
        if (member.getId() == null) {
            throw new IllegalArgumentException("memberId is required");
        }
        if (member.getName() == null || member.getName().isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (member.getAge() <= 0) {
            throw new IllegalArgumentException("age must be positive");
        }
        if (location == null
                || location.getCity() == null || location.getCity().isBlank()
                || location.getDistrict() == null || location.getDistrict().isBlank()) {
            throw new IllegalArgumentException("city and district are required");
        }

        // MAIN 먼저 오도록 정렬
        List<ImageDto> images = imageEntities.stream()
                .sorted(Comparator.comparing((ProfileImageEntity e) ->
                                e.getRole() != null && e.getRole().name().equalsIgnoreCase("MAIN")
                        ).reversed()
                )
                .map(e -> ImageDto.builder()
                        .url(e.getUrl())
                        .type(e.getType())
                        .role(e.getRole())
                        .build())
                .toList();

        List<String> interests = interestEntities.stream()
                .map(InterestEntity::getTag)
                .filter(tag -> tag != null && !tag.isBlank())
                .toList();

        if (interests.isEmpty()) {
            throw new IllegalArgumentException("interests must not be empty");
        }

        return ProfileResponse.builder()
                .memberId(member.getId())
                .name(member.getName())
                .age(member.getAge())
                .city(location.getCity())
                .district(location.getDistrict())
                .images(images)
                .interests(interests)
                .build();
    }
}
