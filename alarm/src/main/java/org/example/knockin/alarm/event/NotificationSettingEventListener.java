package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.NotificationSettingServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationSettingEventListener {

    private final NotificationSettingServiceImpl notificationSettingService;

    @EventListener
    public void handle(NotificationSettingSaveEvent event) {
        notificationSettingService.saveAllAlarmSettingsByMemberId(event.memberId());
    }
}
