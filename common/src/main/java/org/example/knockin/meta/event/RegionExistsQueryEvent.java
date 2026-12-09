package org.example.knockin.meta.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class RegionExistsQueryEvent extends SynchronousQueryEvent<Long> {

    private final Long regionId;

    public RegionExistsQueryEvent(Long regionId) {
        this.regionId = regionId;
    }
}
