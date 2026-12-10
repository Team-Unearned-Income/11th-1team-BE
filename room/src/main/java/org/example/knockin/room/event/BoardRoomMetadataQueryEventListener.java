package org.example.knockin.room.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.room.service.impl.BoardRoomMetadataQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardRoomMetadataQueryEventListener {
    private final BoardRoomMetadataQueryService service;

    @EventListener
    public void handle(RoomTypeCatalogQueryEvent event) {
        event.complete(service.findTypeCatalog());
    }

    @EventListener
    public void handle(RoomExtraOptionsQueryEvent event) {
        event.complete(service.findOptions(event.getOptionIds()));
    }
}
