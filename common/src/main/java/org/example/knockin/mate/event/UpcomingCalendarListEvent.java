package org.example.knockin.mate.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
@RequiredArgsConstructor
public class UpcomingCalendarListEvent extends SynchronousQueryEvent<MyRoommateUpcomingCalendarListDto.Response> {
    private final Long memberId;
}
