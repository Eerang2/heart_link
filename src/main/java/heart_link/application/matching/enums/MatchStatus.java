package heart_link.application.matching.enums;

import lombok.Getter;

@Getter
public enum MatchStatus {

    PENDING,     // 대기
    ACCEPTED,    // 수락
    REJECTED,    // 거절
    BLOCKED      // 차단
}
