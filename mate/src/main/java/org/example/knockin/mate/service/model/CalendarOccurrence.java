package org.example.knockin.mate.service.model;

import java.time.LocalDateTime;
import org.example.knockin.mate.entity.RoommateCalendar;
import org.example.knockin.mate.repository.row.CalendarBasicRow;

public record CalendarOccurrence<R extends CalendarBasicRow>(
        R row,
        LocalDateTime startDate,
        LocalDateTime endDate
) {
    public boolean isAllDay() {
        return RoommateCalendar.isAllDay(startDate, endDate);
    }

    public LocalDateTime endExclusive() {
        return isAllDay() ? startDate.toLocalDate().plusDays(1).atStartOfDay() : endDate;
    }

    public boolean overlaps(LocalDateTime from, LocalDateTime to) {
        return startDate.isBefore(to) && endExclusive().isAfter(from);
    }
}
