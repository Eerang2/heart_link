package heart_link.presentation.admin.data.request;


import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class MemberBanRequest {

    @Size(max = 200)
    private String reason; // 사유 (선택)

    // 임시 밴 만료시간 (영구 밴이면 null)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime until;
}
