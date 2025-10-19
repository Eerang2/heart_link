package heart_link.presentation.report.data.request;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

public record MessageSampleRequest(
        Side from,          // "ME" | "OTHER"  (프론트는 "me"/"other" 보냄)
        String text,
        Long timeEpochMillis // 프론트에서 넘긴 ms 타임스탬프(Number)
) {
    public enum Side {
        ME, OTHER;

        @JsonCreator
        public static Side from(String v) {
            return Side.valueOf(v.toUpperCase(Locale.ROOT));
        }
    }
}
