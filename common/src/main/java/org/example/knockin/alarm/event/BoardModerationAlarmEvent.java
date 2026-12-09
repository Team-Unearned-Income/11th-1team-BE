package org.example.knockin.alarm.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class BoardModerationAlarmEvent extends SynchronousQueryEvent<Boolean> {

    private final Long memberId;
    private final String title;
    private final String contents;
    private final String deepLink;
    private final String eventName;

    public BoardModerationAlarmEvent(Long memberId, String title, String contents, String deepLink, String eventName) {
        this.memberId = memberId;
        this.title = title;
        this.contents = contents;
        this.deepLink = deepLink;
        this.eventName = eventName;
    }
}
