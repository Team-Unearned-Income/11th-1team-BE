package org.example.knockin.meta.event;

import java.util.Optional;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class RegionFullNameQueryEvent extends SynchronousQueryEvent<Optional<String>> {
    private final Long regionId;

    public RegionFullNameQueryEvent(Long regionId) {
        this.regionId = regionId;
    }
}
