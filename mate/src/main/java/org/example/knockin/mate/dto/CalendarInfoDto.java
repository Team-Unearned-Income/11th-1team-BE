package org.example.knockin.mate.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class CalendarInfoDto {
    @Data
    public static class Request {
    }

    @Data
    @Builder
    @AllArgsConstructor
    public static class Response {
        @Schema(description = "카테고리 목록")
        private List<Category> categorys;

        @Schema(description = "룸메이트 목록")
        private List<Roommate> roomMates;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class Category {
            @Schema(description = "카테고리 이름")
            private String name;
            @Schema(description = "카테고리 색상")
            private String color;
            @Schema(description = "카테고리 고유번호")
            private Long categoryId;
        }

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class Roommate {
            @Schema(description = "룸메이트 이름")
            private String name;
            @Schema(description = "룸메이트 유저 고유번호")
            private String memberId;
        }
    }
}