package org.example.knockin.mate.event;

import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.mate.dto.MyRoommateMonthlyCalendarListDto.CalendarDay;

@Getter
@RequiredArgsConstructor
public class TwoWeekCalendarDaysQueryEvent extends SynchronousQueryEvent<List<CalendarDay>> {
    private final Long myRoommateId;
}
