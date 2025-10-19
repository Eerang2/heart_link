package heart_link.presentation.member.data.response;

import heart_link.application.exceptions.enums.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ErrorCodeResponse {
    private String code;
    private String message;

    public static ErrorCodeResponse from(ErrorCode errorCode) {
        return new ErrorCodeResponse(errorCode.getCode(), errorCode.getMessage());
    }
}
