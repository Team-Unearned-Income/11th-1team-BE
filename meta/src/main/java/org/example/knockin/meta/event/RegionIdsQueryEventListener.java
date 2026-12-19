package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.service.impl.RegionLookupService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegionIdsQueryEventListener {
    private final RegionLookupService service;

    @EventListener
    public void handle(RegionIdsQueryEvent event) {
        event.complete(service.findRegionIds(event.getAncestorIds(), event.getKeyword(), event.isIgnoreCase()));
    }
}
