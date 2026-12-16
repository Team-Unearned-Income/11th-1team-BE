package org.example.knockin.alarm.service.impl;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.Alarm;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.event.MemberExistsQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BoardModerationNotificationService {
    private final ApplicationEventPublisher eventPublisher;
    private final AlarmServiceImpl alarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    public void notifyModeration(Long memberId, String title, String contents, String eventName, String deepLink) {
        new MemberExistsQueryEvent(memberId).publish(eventPublisher);
        Alarm alarm = Alarm.builder().title(title).contents(contents)
                .isRead(false).memberId(memberId).expiredAt(LocalDateTime.now().plusDays(1))
                .type(AlarmType.DEFAULT).build();
        alarmService.sendToClient(memberId, eventName, alarm);
        pushNotificationService.send(memberId, AlarmSettingType.NOTIFICATION, title, contents, deepLink);
    }
}
