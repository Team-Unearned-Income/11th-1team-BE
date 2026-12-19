package org.example.knockin.mate.event;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class MyRoommateUpcomingCalendarListDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        @Schema(description = "다가오는 일정 목록")
        private List<CalendarItem> calendars;
    }

    @Data
    @Builder
    @AllArgsConstructor
    public static class CalendarItem {
        @Schema(description = "캘린더 일정 고유 식별 ID")
        private Long calendarId;

        @Schema(description = "일정 제목")
        private String title;

        @Schema(description = "일정 날짜 (반복 일정은 해당 회차 시작일)")
        private LocalDate targetDate;

        @Schema(description = "카테고리 색상 코드")
        private String categoryColor;

        @Schema(description = "담당자 목록")
        private List<DailyCalendarMemberDto> calendarMembers;
    }
}
