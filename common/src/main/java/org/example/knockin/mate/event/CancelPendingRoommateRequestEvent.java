package org.example.knockin.mate.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class CancelPendingRoommateRequestEvent extends SynchronousQueryEvent<Boolean> {
    private final Long chatRoomId;

    public CancelPendingRoommateRequestEvent(Long chatRoomId) {
        this.chatRoomId = chatRoomId;
    }
}
