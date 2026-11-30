package org.example.knockin.room.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class RoomTypeExistsQueryEvent extends SynchronousQueryEvent<Long> {

    private final Long roomTypeId;

    public RoomTypeExistsQueryEvent(Long roomTypeId) {
        this.roomTypeId = roomTypeId;
    }
}
