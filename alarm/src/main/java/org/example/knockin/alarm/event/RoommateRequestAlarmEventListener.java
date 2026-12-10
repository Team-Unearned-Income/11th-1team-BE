package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.RoommateRequestNotificationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoommateRequestAlarmEventListener {
    private final RoommateRequestNotificationService service;

    @EventListener
    public void handle(RoommateRequestAlarmEvent event) {
        service.notifyRequest(event.getReceiverId(), event.getRequestId(), event.getTitle(), event.getContents(), event.getDeepLink());
        event.complete();
    }
}
