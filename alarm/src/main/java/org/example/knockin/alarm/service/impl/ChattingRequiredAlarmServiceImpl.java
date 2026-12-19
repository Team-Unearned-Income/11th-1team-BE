package org.example.knockin.alarm.service.impl;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.event.MemberLatestNameQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.alarm.entity.ChattingRequiredAlarm;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChattingRequiredAlarmServiceImpl {
    private final ApplicationEventPublisher eventPublisher;
    private final AlarmServiceImpl alarmService;
    @Value("${policy.request-alarm.expire-days}")
    private int requestAlarmExpireDays;

    public void send(Long receiverId, Long actorId, Long chattingRequiredId, String alarmTemplate) {
        String actorName = new MemberLatestNameQueryEvent(actorId).publish(eventPublisher);
        String message = String.format(alarmTemplate, actorName);

        ChattingRequiredAlarm alarm = ChattingRequiredAlarm.builder()
                .memberId(receiverId)
                .title(message)
                .contents(message)
                .isRead(false)
                .expiredAt(LocalDateTime.now().plusDays(requestAlarmExpireDays))
                .type(AlarmType.CHATTING_REQUIRED)
                .chattingRequiredId(chattingRequiredId)
                .build();

        alarmService.sendToClient(receiverId, AlarmType.CHATTING_REQUIRED.name(), alarm);
    }
}
