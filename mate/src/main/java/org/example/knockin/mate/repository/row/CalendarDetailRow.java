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
        RepeatType repeatType,
        Long categoryId,
        String categoryName,
        String categoryColor
) {
}
