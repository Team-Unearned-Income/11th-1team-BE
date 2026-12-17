package org.example.knockin.util.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.example.knockin.mate.dto.MyRoommateCardDto;
import org.example.knockin.mate.dto.MyRoommateCardDto.Response.MyRoommateInfo;
import org.example.knockin.mate.dto.MyRoommateMonthlyCalendarListDto.CalendarDay;
import org.example.knockin.mate.event.MyRoommateUpcomingCalendarListDto.CalendarItem;

public class HomeDto {

    @Data
    public static class Request {
    }

    @Data
    @Builder
    @AllArgsConstructor
    public static class Response {
        @Schema(description = "내 룸메 고유 식별 ID")
        private Long id;

        @Schema(description = "내 룸메 정보")
        private MyRoommateInfo myRoommateInfo;

        @Schema(description = "채팅방 고유 식별 ID")
        private Long chatRoomId;

        @Schema(description = "궁합 점수")
        private Integer score;

        @Schema(description = "이번 주 일요일부터 다음 주 토요일까지 14일간의 날짜별 일정 유무와 카테고리 색상 (한국 시간)")
        private List<CalendarDay> calendarDays;

        @Schema(description = "오늘부터 다음 주 토요일까지 시작하는 일정 최대 3건 (한국 시간)")
        private List<CalendarItem> upComings;

        public static Response of(MyRoommateCardDto.Response roommateCard, List<CalendarDay> calendarDays, List<CalendarItem> upcomings) {
            return Response.builder()
                    .id(roommateCard.getId())
                    .myRoommateInfo(roommateCard.getMyRoommateInfo())
                    .chatRoomId(roommateCard.getChatRoomId())
                    .score(roommateCard.getScore())
                    .calendarDays(calendarDays)
                    .upComings(upcomings)
                    .build();
        }
    }
}
