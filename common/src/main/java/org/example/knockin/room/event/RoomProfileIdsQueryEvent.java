package org.example.knockin.room.event;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.room.entity.RoomProfileType;

@Getter
public final class RoomProfileIdsQueryEvent extends SynchronousQueryEvent<Map<Long, RoomProfileIdsQueryEvent.ProfileInfo>> {
    private final List<Long> memberIds;

    public RoomProfileIdsQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }

    public record ProfileInfo(Long roomProfileId, RoomProfileType type) {
    }
}
