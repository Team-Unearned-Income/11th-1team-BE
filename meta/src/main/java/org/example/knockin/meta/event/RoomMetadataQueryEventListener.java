package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.service.impl.RoomMetadataQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoomMetadataQueryEventListener {
    private final RoomMetadataQueryService service;

    @EventListener
    public void handle(FileDetailsQueryEvent event) {
        event.complete(service.findFileDetails(event.getFileIds()));
    }

    @EventListener
    public void handle(RegionHierarchyQueryEvent event) {
        event.complete(service.findRegionHierarchy(event.getRegionIds()));
    }
}
