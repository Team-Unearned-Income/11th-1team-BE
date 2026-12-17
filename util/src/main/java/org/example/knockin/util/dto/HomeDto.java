package org.example.knockin.util.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.example.knockin.mate.dto.MyRoommateCardDto;
import org.example.knockin.mate.dto.MyRoommateCardDto.Response.MyRoommateInfo;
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

        @Schema(description = "다가오는 일정 목록")
        private List<CalendarItem> calendars;

        public static Response of(MyRoommateCardDto.Response roommateCard, List<CalendarItem> calendars) {
            return Response.builder()
                    .id(roommateCard.getId())
                    .myRoommateInfo(roommateCard.getMyRoommateInfo())
                    .chatRoomId(roommateCard.getChatRoomId())
                    .score(roommateCard.getScore())
                    .calendars(calendars)
                    .build();
        }
    }
}
