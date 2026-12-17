package org.example.knockin.mate.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class CalendarDto {
    public interface Create extends Default {}

    @Data
    public static class Request {
        @Valid
        @NotNull
        @Schema(description = "캘린더 정보")
        private CalendarInfoDto calendar;

        @NotNull
        @Schema(description = "카테고리 고유 식별 ID")
        private Long categoryId;

        @Valid
        @Schema(description = "일반 일정 수정 시 반복 전환 설정. 생략하면 일반 일정 유지")
        private RepeatCalendarDto.RepeatCalendarInfo repeatInfo;

        @NotEmpty
        @Schema(description = "담당자 목록")
        private List<Long> memberIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        @Schema(description = "수정 일시")
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarInfoDto {
        @NotNull
        @Schema(description = "내 룸메 고유 식별 ID")
        private Long myRoommateId;

        @NotBlank
        @Size(min = 1, max = 50)
        @Schema(description = "일정 제목")
        private String title;

        @NotBlank
        @Size(min = 1, max = 500)
        @Schema(description = "일정 내용")
        private String contents;

        @NotNull
        @Schema(description = "일정 시작일")
        private LocalDateTime startDate;

        @NotNull
        @Schema(description = "일정 종료일 (하루종일 일정은 종료 날짜까지 포함)")
        private LocalDateTime endDate;

        @NotNull(groups = Create.class)
        @Schema(description = "하루 종일 여부 (등록 시 필수, 수정 시 생략하면 기존 값 유지)")
        private Boolean isAllDay;
    }
}
