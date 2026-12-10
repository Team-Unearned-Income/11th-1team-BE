package org.example.knockin.meta.event;

import java.util.List;
import java.util.Objects;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class RegionIdsQueryEvent extends SynchronousQueryEvent<List<Long>> {
    private final List<Long> ancestorIds;
    private final String keyword;
    private final boolean ignoreCase;

    public RegionIdsQueryEvent(List<Long> ancestorIds, String keyword, boolean ignoreCase) {
        this.ancestorIds = ancestorIds == null ? List.of()
                : ancestorIds.stream().filter(Objects::nonNull).distinct().toList();
        this.keyword = keyword;
        this.ignoreCase = ignoreCase;
    }
}
