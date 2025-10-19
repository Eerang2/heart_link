package heart_link.application.matching.strategy.data;

import heart_link.application.member.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@Builder
public class MatchParam {

    private Long currentId;
    private Gender lookingFor;
    private int page;

    private Double lat;
    private Double lon;
    private List<String> interests;
    List<Long> excludeIds;

    public static MatchParam ofRandom(Long currentId, Gender lookingFor, int page, List<Long> excludeIds) {
        return MatchParam.builder()
                .currentId(currentId)
                .lookingFor(lookingFor)
                .page(page)
                .excludeIds(excludeIds)
                .build();
    }
}
