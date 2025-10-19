package heart_link.presentation.community.data.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CommunityRequest {

    private String category; // REVIEW / FREE / COURSE
    private String title;
    private String content;

}
