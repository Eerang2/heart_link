package heart_link.application.es.data;

import heart_link.application.member.enums.Gender;
import heart_link.application.member.enums.ImageRole;
import heart_link.application.member.enums.ProviderType;
import heart_link.application.member.repository.entity.MemberEntity;
import heart_link.application.member.repository.entity.MemberLocationEntity;
import heart_link.application.member.repository.entity.ProfileImageEntity;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.List;

/**
 * ES 전용 유저 정보 DTO
 */
@Document(indexName = "member_profiles")
public record MemberProfileDocument(

    // 이 필드가 Elasticsearch 문서의 _id로 사용될 것임을 나타냅니다.
    // RDBMS의 MemberEntity.id와 동일하게 매핑될 것입니다.
    @Id
    Long memberId,

    @Field(type = FieldType.Keyword)
    String name,

    @Field(type = FieldType.Keyword)
    String email,

    @Field(type = FieldType.Integer)
    Integer age,

    @Field(type = FieldType.Keyword)
    Gender gender,

    @Field(type = FieldType.Keyword)
    Gender lookingFor,

    @Field(type = FieldType.Keyword)
    String birth,

    @Field(type = FieldType.Keyword)
    ProviderType providerType,

    @Field(type = FieldType.Keyword)
    List<String> interests,

    @Field(type = FieldType.Keyword)
    String city,

    @Field(type = FieldType.Keyword)
    String district,

    @GeoPointField
    GeoPoint location,

    @Field(type = FieldType.Keyword, name = "mainImageUrl")
    String mainImageUrl,

    @Field(type = FieldType.Keyword, name = "subImageUrl")
    List<String> subImageUrl
) {

    /**
     * RDBMS 엔티티 기반으로 Document 생성하는 팩토리 메서드
     */
    public static MemberProfileDocument from(MemberEntity memberEntity,
                                             List<String> interestEntity,
                                             MemberLocationEntity locationEntity,
                                             List<ProfileImageEntity> imageEntities) {
        return new MemberProfileDocument(
                memberEntity.getId(),
                memberEntity.getName(),
                memberEntity.getEmail(),
                memberEntity.getAge(),
                memberEntity.getGender(),
                memberEntity.getLookingFor(),
                memberEntity.getBirth(),
                memberEntity.getProviderType(),
                interestEntity,
                locationEntity != null ? locationEntity.getCity() : null,
                locationEntity != null ? locationEntity.getDistrict() : null,
                (locationEntity != null && locationEntity.getLat() != null && locationEntity.getLng() != null)
                        ? new GeoPoint(locationEntity.getLat(), locationEntity.getLng())
                        : null,
                processMainImageUrl(imageEntities),
                processSubImageUrl(imageEntities)
        );
    }

    private static String processMainImageUrl(List<ProfileImageEntity> imageEntities) {
        return imageEntities.stream()
                .filter(img -> img.getRole() == ImageRole.MAIN)
                .findFirst()
                .map(ProfileImageEntity::getUrl)
                .orElse(null);
    }

    private static List<String> processSubImageUrl(List<ProfileImageEntity> imageEntities) {
        return imageEntities.stream()
                .filter(img -> img.getRole() == ImageRole.SUB)
                .map(ProfileImageEntity::getUrl)
                .toList();
    }

    /**
     * 기존 Document + 새 데이터 머지
     */
    public static MemberProfileDocument merge(MemberProfileDocument existing,
                                              MemberEntity member,
                                              List<String> interests,
                                              MemberLocationEntity location,
                                              String mainImageUrl,
                                              List<String> subImageUrl) {
        return new MemberProfileDocument(
                existing.memberId(),
                member != null ? member.getName() : existing.name(),
                member != null ? member.getEmail() : existing.email(),
                member != null ? member.getAge() : existing.age(),
                member != null ? member.getGender() : existing.gender(),
                member != null ? member.getLookingFor() : existing.lookingFor(),
                member != null ? member.getBirth() : existing.birth(),
                member != null ? member.getProviderType() : existing.providerType(),
                interests != null ? interests : existing.interests(),
                location != null ? location.getCity() : existing.city(),
                location != null ? location.getDistrict() : existing.district(),
                (location != null && location.getLat() != null && location.getLng() != null)
                        ? new GeoPoint(location.getLat(), location.getLng())
                        : existing.location(),
                mainImageUrl != null ? mainImageUrl : existing.mainImageUrl(),
                subImageUrl != null ? subImageUrl : existing.subImageUrl()
        );
    }
}
