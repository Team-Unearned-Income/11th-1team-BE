package org.example.knockin.mate.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public final class RoommateMemberIdsQueryEvent extends SynchronousQueryEvent<List<Long>> {
    private final List<Long> memberIds;

    public RoommateMemberIdsQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }
}
