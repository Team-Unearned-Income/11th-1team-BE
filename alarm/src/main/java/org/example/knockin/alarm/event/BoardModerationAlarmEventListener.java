package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.BoardModerationNotificationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardModerationAlarmEventListener {
    private final BoardModerationNotificationService service;

    @EventListener
    public void handle(BoardModerationAlarmEvent event) {
        service.notifyModeration(event.getMemberId(), event.getTitle(), event.getContents(), event.getEventName(), event.getDeepLink());
        event.complete(true);
    }
}
