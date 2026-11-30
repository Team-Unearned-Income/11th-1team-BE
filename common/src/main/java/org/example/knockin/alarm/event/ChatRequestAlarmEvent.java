package org.example.knockin.alarm.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class ChatRequestAlarmEvent extends SynchronousQueryEvent<Boolean> {
    private final Long receiverId;
    private final Long senderId;
    private final Long requestId;
    private final String template;

    public ChatRequestAlarmEvent(Long receiverId, Long senderId, Long requestId, String template) {
        this.receiverId = receiverId;
        this.senderId = senderId;
        this.requestId = requestId;
        this.template = template;
    }
}
