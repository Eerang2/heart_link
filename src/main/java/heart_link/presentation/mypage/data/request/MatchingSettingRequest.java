package heart_link.presentation.mypage.data.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class MatchingSettingRequest {
    private boolean romanceMatching;
    private boolean friendMatching;
}
