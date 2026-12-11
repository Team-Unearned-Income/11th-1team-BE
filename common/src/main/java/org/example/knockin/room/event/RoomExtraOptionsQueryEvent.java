package org.example.knockin.room.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class RoomExtraOptionsQueryEvent extends SynchronousQueryEvent<List<RoomExtraOptionsQueryEvent.Info>> {
    public interface Info {
        Long id();
        String name();
        String imageUrl();
        boolean deleted();
    }
    private final List<Long> optionIds;

    public RoomExtraOptionsQueryEvent(List<Long> optionIds) {
        this.optionIds = List.copyOf(optionIds);
    }
}
