package org.example.knockin.mate.event;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.mate.entity.RoommateRequiredStatus;

@Getter
public class ChatRoommateStatusesQueryEvent extends SynchronousQueryEvent<Map<Long, ChatRoommateStatusesQueryEvent.Status>> {
    public interface Status {
        RoommateRequiredStatus status();
        boolean roommate();
    }

    private final List<Long> chatRoomIds;

    public ChatRoommateStatusesQueryEvent(List<Long> chatRoomIds) {
        this.chatRoomIds = List.copyOf(chatRoomIds);
    }
}
