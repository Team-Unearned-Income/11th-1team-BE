package org.example.knockin.mate.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.example.knockin.mate.repository.row.CalendarDetailRow;
import org.example.knockin.mate.repository.row.DailyCalendarRow;
import org.example.knockin.mate.repository.row.MonthlyCalendarRow;

public interface RoommateCalendarRepositoryCustom {
    List<DailyCalendarRow> findDailyCalendarList(Long myRoommateId, LocalDateTime from, LocalDateTime to);

    List<MonthlyCalendarRow> findMonthlyCalendarList(Long myRoommateId, LocalDateTime from, LocalDateTime to);

    Optional<CalendarDetailRow> findDetail(Long myRoommateId, Long calendarId);
}
