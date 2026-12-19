package org.example.knockin.meta.event;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class RegionHierarchyQueryEvent extends SynchronousQueryEvent<Map<Long, RegionHierarchyQueryEvent.Info>> {
    public interface Info {
        Long id();
        String name();
        String parentName();
        String grandParentName();
    }

    private final List<Long> regionIds;

    public RegionHierarchyQueryEvent(List<Long> regionIds) {
        this.regionIds = List.copyOf(regionIds);
    }
}
