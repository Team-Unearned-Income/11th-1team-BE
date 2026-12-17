package org.example.knockin.mate.repository.row;

import java.time.LocalDateTime;
import org.example.knockin.mate.entity.RepeatType;

public interface CalendarBasicRow {
    Long calendarId();
    Boolean isAllDay();
    LocalDateTime startDate();
    LocalDateTime endDate();
    Long repeatCalendarId();
    LocalDateTime repeatEndDate();
    RepeatType repeatType();

    default boolean isRepeat() {
        return repeatCalendarId() != null;
    }
}
