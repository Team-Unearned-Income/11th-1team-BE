package org.example.knockin.mate.service.model;

import java.time.LocalDateTime;
import org.example.knockin.mate.repository.row.CalendarBasicRow;

public record CalendarOccurrence<R extends CalendarBasicRow>(
        R row,
        LocalDateTime startDate,
        LocalDateTime endDate
) {
    public boolean isAllDay() {
        return Boolean.TRUE.equals(row.isAllDay());
    }

    public LocalDateTime endExclusive() {
        return isAllDay() ? endDate.toLocalDate().plusDays(1).atStartOfDay() : endDate;
    }

    public boolean overlaps(LocalDateTime from, LocalDateTime to) {
        LocalDateTime start = isAllDay() ? startDate.toLocalDate().atStartOfDay() : startDate;
        if (!isAllDay() && startDate.equals(endDate)) {
            return !startDate.isBefore(from) && startDate.isBefore(to);
        }
        return start.isBefore(to) && endExclusive().isAfter(from);
    }
}
