package org.example.knockin.mate.repository.row;

import java.time.LocalDateTime;
import org.example.knockin.mate.entity.RepeatType;

public record UpcomingCalendarRow(
        Long calendarId,
        String title,
        LocalDateTime startDate,
        LocalDateTime endDate,
        String categoryColor,
        Long repeatCalendarId,
        LocalDateTime repeatEndDate,
        RepeatType repeatType,
        Boolean isAllDay
) implements CalendarBasicRow {
}
