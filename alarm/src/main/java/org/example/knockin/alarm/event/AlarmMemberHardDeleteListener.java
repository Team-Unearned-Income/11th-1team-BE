package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.AlarmServiceImpl;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AlarmMemberHardDeleteListener {
    private final AlarmServiceImpl alarmService;

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.Alarms event) {
        alarmService.deleteForMembers(event.getMemberIds(), event.getChatRequestIds(),
                event.getMatchingRequestIds(), event.getCalendarIds());
        event.complete();
    }
}
