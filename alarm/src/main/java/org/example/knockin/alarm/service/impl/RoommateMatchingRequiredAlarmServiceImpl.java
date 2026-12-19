package org.example.knockin.alarm.service.impl;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.alarm.entity.RoommateMatchingRequiredAlarm;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoommateMatchingRequiredAlarmServiceImpl {
    private final AlarmServiceImpl alarmService;
    @Value("${policy.request-alarm.expire-days}")
    private int requestAlarmExpireDays;

    public void send(Long receiverId, String title, String contents, Long requiredId) {
        RoommateMatchingRequiredAlarm alarm = RoommateMatchingRequiredAlarm.builder()
                .memberId(receiverId)
                .title(title)
                .contents(contents)
                .expiredAt(LocalDateTime.now().plusDays(requestAlarmExpireDays))
                .type(AlarmType.ROOM_MATCHING)
                .roommateMatchingRequiredId(requiredId)
                .build();

        alarmService.sendToClient(receiverId, AlarmType.ROOM_MATCHING.name(), alarm);
    }
}
