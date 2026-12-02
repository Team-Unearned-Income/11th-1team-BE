package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.NotificationSettingServiceImpl;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class NotificationSettingEventListener {

    private final NotificationSettingServiceImpl notificationSettingService;

    @TransactionalEventListener
    public void handle(NotificationSettingSaveEvent event) {
        Long memberId = event.memberId();
        notificationSettingService.saveAllAlarmSettingsByMemberId(memberId);
    }
}
