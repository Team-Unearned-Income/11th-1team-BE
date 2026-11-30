package org.example.knockin.room.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class RoomExtraOptionIdsQueryEvent extends SynchronousQueryEvent<List<Long>> {

    private final List<Long> optionIds;

    public RoomExtraOptionIdsQueryEvent(List<Long> optionIds) {
        this.optionIds = List.copyOf(optionIds);
    }
}
