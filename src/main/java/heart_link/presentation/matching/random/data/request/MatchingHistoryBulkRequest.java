package heart_link.presentation.matching.random.data.request;

import java.util.List;

public record MatchingHistoryBulkRequest(
        List<Long> profileIds,
        Integer page,
        Integer count
) {
}
