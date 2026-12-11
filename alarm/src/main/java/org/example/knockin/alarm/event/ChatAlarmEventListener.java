package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.ChatNotificationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatAlarmEventListener {
    private final ChatNotificationService service;

    @EventListener
    public void handle(ChatMessagePushEvent event) {
        service.notifyMessage(event.getReceiverId(), event.getSenderId(), event.getChatRoomId(), event.getContents());
        event.complete(true);
    }

    @EventListener
    public void handle(ChatRequestAlarmEvent event) {
        service.notifyRequest(event.getReceiverId(), event.getSenderId(), event.getRequestId(), event.getTemplate());
        event.complete(true);
    }
}
