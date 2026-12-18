package org.example.knockin.mate.service.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.function.UnaryOperator;

/** Maps old occurrence starts to an edited series without treating months as fixed durations. */
public record CalendarOccurrenceShift(LocalDateTime originalStart, LocalDateTime updatedStart,
                                      boolean monthly) implements UnaryOperator<LocalDateTime> {
    @Override
    public LocalDateTime apply(LocalDateTime occurrence) {
        if (!monthly) {
            return occurrence.plus(Duration.between(originalStart, updatedStart));
        }
        YearMonth month = targetMonth(occurrence);
        return month.isValidDay(updatedStart.getDayOfMonth())
                ? month.atDay(updatedStart.getDayOfMonth()).atTime(updatedStart.toLocalTime()) : null;
    }

    public LocalDateTime firstStart(LocalDateTime oldStart) {
        if (!monthly) return apply(oldStart);
        YearMonth month = targetMonth(oldStart);
        while (!month.isValidDay(updatedStart.getDayOfMonth())) {
            month = month.plusMonths(1);
        }
        return month.atDay(updatedStart.getDayOfMonth()).atTime(updatedStart.toLocalTime());
    }

    private YearMonth targetMonth(LocalDateTime occurrence) {
        long months = ChronoUnit.MONTHS.between(YearMonth.from(originalStart), YearMonth.from(occurrence));
        return YearMonth.from(updatedStart).plusMonths(months);
    }
}
