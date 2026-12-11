package org.example.knockin.room.event;

import java.util.List;
import java.util.Map;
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
        event.complete(Map.copyOf(service.findTypeCatalog()));
    }

    @EventListener
    public void handle(RoomExtraOptionsQueryEvent event) {
        event.complete(List.copyOf(service.findOptions(event.getOptionIds())));
    }
}
