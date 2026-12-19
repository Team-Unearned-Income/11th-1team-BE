package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.service.impl.RegionQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegionQueryEventListener {
    private final RegionQueryService service;

    @EventListener
    public void handle(RegionExistsQueryEvent event) {
        event.complete(service.findExistingRegionId(event.getRegionId()));
    }

    @EventListener
    public void handle(RegionFullNameQueryEvent event) {
        event.complete(service.findFullName(event.getRegionId()));
    }

    @EventListener
    public void handle(OnboardingRegionIdsQueryEvent event) {
        event.complete(service.findRegionIds(event.getRegionIds()));
    }
}
