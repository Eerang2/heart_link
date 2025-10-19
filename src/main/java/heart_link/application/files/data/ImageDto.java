package heart_link.application.files.data;

import heart_link.application.member.enums.ImageRole;
import heart_link.application.member.enums.ImageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ImageDto {
    private String url;
    private ImageType type;   // JPG, JPEG 등
    private ImageRole role;
}
