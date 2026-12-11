package org.example.knockin.room.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.room.service.impl.RoomBackOfficeService;
import org.example.knockin.meta.event.FileNamesQueryEvent;
import org.example.knockin.meta.event.FileUploadEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoomBackOfficeEventListener {
    private final RoomBackOfficeService service;

    @EventListener
    public void handle(RoomBackOfficeEvents.SaveRoomType event) {
        event.complete(service.saveRoomType(event.getRequest(), event.getFile()));
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.FindRoomTypeList event) {
        event.complete(service.findRoomTypeList(event.getPageable()));
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.ModifyRoomType event) {
        event.complete(service.modifyRoomType(event.getRequest(), event.getRoomTypeId(), event.getFile()));
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.DeleteRoomType event) {
        event.complete(service.deleteRoomType(event.getRoomTypeId()));
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.FindRoomType event) {
        event.complete(service.findRoomType(event.getRoomTypeId()));
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.SaveRoomAddOptions event) {
        event.complete(service.saveRoomAddOptions(event.getRequest(), event.getFile()));
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.FindRoomAddOptionsList event) {
        event.complete(service.findRoomAddOptionsList(event.getPageable()));
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.ModifyRoomAddOptions event) {
        event.complete(service.modifyRoomAddOptions(event.getRequest(), event.getId(), event.getFile()));
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.DeleteRoomAddOptions event) {
        event.complete(service.deleteRoomAddOptions(event.getId()));
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.FindRoomAddOptions event) {
        event.complete(service.findRoomAddOptions(event.getId()));
    }
}
