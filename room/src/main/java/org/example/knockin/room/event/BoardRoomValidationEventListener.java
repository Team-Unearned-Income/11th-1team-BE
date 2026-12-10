package org.example.knockin.room.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.room.service.impl.BoardRoomValidationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardRoomValidationEventListener {
    private final BoardRoomValidationService service;

    @EventListener
    public void handle(RoomTypeExistsQueryEvent event) {
        event.complete(service.findTypeId(event.getRoomTypeId()));
    }

    @EventListener
    public void handle(RoomExtraOptionIdsQueryEvent event) {
        event.complete(service.findOptionIds(event.getOptionIds()));
    }
}
