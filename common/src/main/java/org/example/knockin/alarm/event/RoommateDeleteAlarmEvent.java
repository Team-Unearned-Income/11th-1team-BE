package org.example.knockin.alarm.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
@RequiredArgsConstructor
public class RoommateDeleteAlarmEvent extends SynchronousQueryEvent<Boolean> {
    private final Long receiverId;
    private final String senderName;
}
