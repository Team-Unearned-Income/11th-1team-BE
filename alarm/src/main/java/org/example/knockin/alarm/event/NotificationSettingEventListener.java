package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.NotificationSettingServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class NotificationSettingEventListener {

    private final NotificationSettingServiceImpl notificationSettingService;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(NotificationSettingSaveEvent event) {
        notificationSettingService.saveAllAlarmSettingsByMemberId(event.memberId());
    }
}
