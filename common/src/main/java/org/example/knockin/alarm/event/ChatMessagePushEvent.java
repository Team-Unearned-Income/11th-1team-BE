package org.example.knockin.alarm.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class ChatMessagePushEvent extends SynchronousQueryEvent<Boolean> {
    private final Long receiverId;
    private final Long senderId;
    private final Long chatRoomId;
    private final String contents;

    public ChatMessagePushEvent(Long receiverId, Long senderId, Long chatRoomId, String contents) {
        this.receiverId = receiverId;
        this.senderId = senderId;
        this.chatRoomId = chatRoomId;
        this.contents = contents;
    }
}
