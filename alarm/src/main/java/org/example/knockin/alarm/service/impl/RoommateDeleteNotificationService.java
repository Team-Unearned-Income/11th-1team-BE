package org.example.knockin.alarm.service.impl;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.Alarm;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.global.entity.RoommateDeleteMessageTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoommateDeleteNotificationService {
    private final AlarmServiceImpl alarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    public void roommateDeleteNotification(Long receiverId, String senderName) {
        RoommateDeleteMessageTemplate template = RoommateDeleteMessageTemplate.DELETE;
        String title = template.formatTitle(senderName);
        String contents = template.formatContents(senderName);
        String deepLink = template.formatDeepLink();

        Alarm alarm = Alarm.builder()
                .title(title)
                .contents(contents)
                .isRead(false)
                .memberId(receiverId)
                .expiredAt(LocalDateTime.now().plusDays(1))
                .type(AlarmType.DEFAULT)
                .build();

        alarmService.sendToClientAfterCommit(receiverId, template.name(), alarm);
        pushNotificationService.send(receiverId, AlarmSettingType.NOTIFICATION, title, contents, deepLink);
    }
}
