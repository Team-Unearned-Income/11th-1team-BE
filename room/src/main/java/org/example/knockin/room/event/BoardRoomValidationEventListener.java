package org.example.knockin.room.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.room.service.impl.RoomExtraOptionServiceImpl;
import org.example.knockin.room.service.impl.RoomTypeServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardRoomValidationEventListener {
    private final RoomTypeServiceImpl roomTypeService;
    private final RoomExtraOptionServiceImpl roomExtraOptionService;

    @EventListener
    public void handle(RoomTypeExistsQueryEvent event) {
        event.complete(roomTypeService.findRoomType(event.getRoomTypeId()).getId());
    }

    @EventListener
    public void handle(RoomExtraOptionIdsQueryEvent event) {
        event.complete(roomExtraOptionService.findAllById(event.getOptionIds()).stream().map(option -> option.getId()).toList());
    }
}
