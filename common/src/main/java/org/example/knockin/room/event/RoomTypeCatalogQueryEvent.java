package org.example.knockin.room.event;

import java.util.Map;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class RoomTypeCatalogQueryEvent extends SynchronousQueryEvent<Map<Long, RoomTypeCatalogQueryEvent.Info>> {
    public interface Info {
        Long id();
        String name();
        String imageUrl();
    }

    public RoomTypeCatalogQueryEvent() {
    }
}
