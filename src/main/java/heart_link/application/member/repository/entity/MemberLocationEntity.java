package heart_link.application.member.repository.entity;

import heart_link.presentation.member.data.request.MemberSignUpRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Member_Location")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MemberLocationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Member_Location_key")
    private Long id;
    private String city;           // 시/도
    private String district;        // 시/군/구
    private Double lat;             // 위도
    private Double lng;             // 경도
    private Long memberId;

    public static MemberLocationEntity of(MemberSignUpRequest request, Long memberId) {
        return MemberLocationEntity.builder()
                .city(request.getCity())
                .district(request.getDistrict())
                .lat(request.getLat())
                .lng(request.getLng())
                .memberId(memberId)
                .build();
    }
}
