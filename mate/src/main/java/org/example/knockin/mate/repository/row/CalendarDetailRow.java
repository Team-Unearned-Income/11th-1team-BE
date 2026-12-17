package org.example.knockin.mate.repository.row;

import java.time.LocalDateTime;
import org.example.knockin.mate.entity.RepeatType;

public record CalendarDetailRow(
        Long calendarId,
        String title,
        String contents,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Long memberId,
        Long repeatCalendarId,
        LocalDateTime repeatEndDate,
        RepeatType repeatType,
        Long categoryId,
        String categoryName,
        String categoryColor,
        Boolean isAllDay
) {

    public boolean isRepeat() {
        return repeatCalendarId != null;
    }
}
