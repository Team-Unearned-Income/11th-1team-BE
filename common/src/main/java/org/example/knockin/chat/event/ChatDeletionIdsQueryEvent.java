package org.example.knockin.chat.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public final class ChatDeletionIdsQueryEvent extends SynchronousQueryEvent<ChatDeletionIdsQueryEvent.Ids> {
    private final List<Long> memberIds;

    public ChatDeletionIdsQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }

    public interface Ids {
        List<Long> requestIds();
        List<Long> roomIds();
        List<Long> scoreIds();
    }
}
