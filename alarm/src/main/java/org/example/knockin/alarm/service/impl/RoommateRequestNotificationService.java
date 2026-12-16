package org.example.knockin.alarm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.event.MemberQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoommateRequestNotificationService {
    private final ApplicationEventPublisher eventPublisher;
    private final RoommateMatchingRequiredAlarmServiceImpl roommateMatchingRequiredAlarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    public void notifyRequest(Long receiverId, Long requestId, String title, String contents, String deepLink) {
        new MemberQueryEvent(receiverId).publish(eventPublisher);
        roommateMatchingRequiredAlarmService.send(receiverId, title, contents, requestId);
        pushNotificationService.send(receiverId, AlarmSettingType.NOTIFICATION,
                title, contents, deepLink);
    }
}
