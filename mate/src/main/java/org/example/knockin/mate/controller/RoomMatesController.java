package org.example.knockin.mate.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.api.CommonResponse;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.mate.dto.*;
import org.example.knockin.mate.dto.HouseRuleDto.Response;
import org.example.knockin.mate.event.MyRoommateUpcomingCalendarListDto;
import org.example.knockin.mate.service.impl.MyRoomMateServiceImpl;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/roommates")
@Tag(name = "8. 룸메이트 관리")
public class RoomMatesController {
    private final MyRoomMateServiceImpl myRoomMateService;

    @GetMapping("/me")
    @Operation(summary = "내 룸메이트 조회")
    public CommonResponse<MyRoommateCardDto.Response> findMyRoomMate(@AuthenticationPrincipal PrincipalDetails details) {
        MyRoommateCardDto.Response response = myRoomMateService.findMyRoommate(details.getMemberId());
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/me/{id}")
    @Operation(summary = "내 룸메이트 삭제")
    public CommonResponse<MyRoommateDto.Response> deleteMyRoomMate(
            @AuthenticationPrincipal PrincipalDetails details,
            @PathVariable Long id
    ) {
        MyRoommateDto.Response response = myRoomMateService.deleteMyRoommate(id, details.getMemberId());
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/me/house-rule")
    @Operation(summary = "하우스룰 등록")
    public CommonResponse<HouseRuleDto.Response> saveHouseRule(
            @AuthenticationPrincipal PrincipalDetails details,
            @Valid @RequestBody HouseRuleDto.Request request
    ) {
        Response response = myRoomMateService.saveHouseRule(request, details.getMemberId());
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/me/house-rule")
    @Operation(summary = "내 하우스룰 목록 조회")
    public CommonResponse<List<HouseRuleListDto.Response>> findHouseRuleList(
            @AuthenticationPrincipal PrincipalDetails details
    ) {
        List<HouseRuleListDto.Response> responses = myRoomMateService.findHouseRuleList(details.getMemberId());
        return CommonResponse.status(HttpStatus.OK).body(responses);
    }

    @GetMapping("/me/house-rule/{id}")
    @Operation(summary = "내 하우스룰 상세 조회")
    public CommonResponse<HouseRuleDetailDto.Response> findHouseRuleDetail(
            @AuthenticationPrincipal PrincipalDetails details,
            @PathVariable Long id
    ) {
        HouseRuleDetailDto.Response response = myRoomMateService.findHouseRuleDetail(details.getMemberId(), id);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/me/house-rule/{id}")
    @Operation(summary = "내 하우스룰 수정")
    public CommonResponse<HouseRuleDto.Response> modifyHouseRule(
            @AuthenticationPrincipal PrincipalDetails details,
            @PathVariable Long id,
            @Valid @RequestBody HouseRuleDto.Request request
    ) {
        Response response = myRoomMateService.modifyHouseRule(details.getMemberId(), id, request);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/me/house-rule/{id}")
    @Operation(summary = "내 하우스룰 삭제")
    public CommonResponse<HouseRuleDto.Response> deleteHouseRuleList(
            @AuthenticationPrincipal PrincipalDetails details,
            @PathVariable Long id
    ) {
        Response response = myRoomMateService.deleteHouseRule(details.getMemberId(), id);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @GetMapping(value = "/me/calendar/monthly")
    @Operation(summary = "내 룸메이트 캘린더 월별 목록 조회")
    public CommonResponse<MyRoommateMonthlyCalendarListDto.Response> findMyRoomMateCalendarList(
            @AuthenticationPrincipal PrincipalDetails details,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month
    ) {
        MyRoommateMonthlyCalendarListDto.Response response = myRoomMateService.findMyMonthlyCalendarList(details.getMemberId(), year, month);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @GetMapping(value = "/me/calendar/daily")
    @Operation(summary = "내 룸메이트 캘린더 일별 목록 조회")
    public CommonResponse<MyRoommateDailyCalendarListDto.Response> findDailyCalendarList(
            @AuthenticationPrincipal PrincipalDetails details,
            @RequestParam Integer year,
            @RequestParam Integer month,
            @RequestParam Integer day
    ) {
        MyRoommateDailyCalendarListDto.Response response = myRoomMateService.findDailyCalendarList(details.getMemberId(), year, month, day);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/me/calendar/upcoming")
    @Operation(
            summary = "내 룸메이트 다가오는 일정 목록 조회",
            description = "시작일과 종료일을 포함한 최대 14일 중 오늘(한국 시간)부터 시작하는 일정을 시간순으로 조회합니다. count는 1~3이며 기본값은 3입니다."
    )
    public CommonResponse<MyRoommateUpcomingCalendarListDto.Response> findUpcomingCalendarList(
            @AuthenticationPrincipal PrincipalDetails details,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "3") @Min(1) @Max(3) Integer count
    ) {
        MyRoommateUpcomingCalendarListDto.Response response = myRoomMateService.findUpcomingCalendarList(
                details.getMemberId(), startDate, endDate, count);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/me/calendar/{id}")
    @Operation(
            summary = "내 룸메이트 캘린더 상세 조회",
            description = "반복 회차를 조회할 때는 목록에서 받은 회차 시작일의 year, month, day를 함께 지정합니다. 생략하면 첫 회차를 조회합니다."
    )
    public CommonResponse<MyRoommateCalendarDetailDto.Response> findMyRoomMateCalendar(
            @PathVariable Long id,
            @AuthenticationPrincipal PrincipalDetails details,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer day
    ) {
        MyRoommateCalendarDetailDto.Response response = myRoomMateService.findCalendarDetail(details.getMemberId(), id, year, month, day);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/me/calendar/info/{id}")
    @Operation(summary = "캘린더 관련 정보 조회")
    public CommonResponse<CalendarInfoDto.Response> findCalendarType(@PathVariable Long id) {
        return CommonResponse.status(HttpStatus.OK).body(myRoomMateService.findCategoryInfo(id));
    }

    @PostMapping("/me/calendar/categories")
    @Operation(summary = "캘린더 타입 추가")
    public CommonResponse<CalendarSaveCategoryDto.Response> createCalendarType(@Valid @RequestBody CalendarSaveCategoryDto.Request request, @AuthenticationPrincipal PrincipalDetails principalDetails) {
        return CommonResponse.status(HttpStatus.OK).body(myRoomMateService.createCalendarType(request, principalDetails.getMemberId()));
    }

    @DeleteMapping("/me/calendar/categories/{id}")
    @Operation(summary = "캘린더 타입 삭제")
    public CommonResponse<CalendarDeleteCategoryDto.Response> createCalendarType(@PathVariable Long id) {
        return CommonResponse.status(HttpStatus.OK).body(myRoomMateService.deleteCalendarType(id));
    }

    @GetMapping("/me/calendar/edit")
    @Operation(summary = "캘린더 편집 폼 조회")
    public CommonResponse<CalendarEditDto.Response> findCalendarEditForm(
            @AuthenticationPrincipal PrincipalDetails details
    ) {
        CalendarEditDto.Response response = myRoomMateService.getRoommateCalendarEditForm(details.getMemberId());
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/me/calendar")
    @Operation(summary = "내 룸메이트 캘린더 일정 저장")
    public CommonResponse<CalendarDto.Response> saveMyRoomMateCalendar(
            @AuthenticationPrincipal PrincipalDetails principalDetails,
            @Validated(CalendarDto.Create.class) @RequestBody CalendarDto.Request request
    ) {
        CalendarDto.Response response = myRoomMateService.saveBasicCalendar(principalDetails.getMemberId(), request);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/me/calendar/repeat")
    @Operation(summary = "내 룸메이트 캘린더 반복 일정 저장")
    public CommonResponse<RepeatCalendarDto.Response> saveMyRepeatRoomMateCalendar(
            @AuthenticationPrincipal PrincipalDetails principalDetails,
            @Validated(CalendarDto.Create.class) @RequestBody RepeatCalendarDto.Request request
    ) {
        RepeatCalendarDto.Response response = myRoomMateService.saveRepeatCalendar(principalDetails.getMemberId(), request);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/me/calendar/{id}")
    @Operation(summary = "내 룸메이트 캘린더 일정 수정")
    public CommonResponse<CalendarDto.Response> modifyMyRoomMateCalendar(
            @PathVariable Long id,
            @Valid @RequestBody CalendarDto.Request request,
            @AuthenticationPrincipal PrincipalDetails details
    ) {
        CalendarDto.Response response = myRoomMateService.modifyCalendar(details.getMemberId(), id, request);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/me/calendar/repeat/{id}")
    @Operation(summary = "내 룸메이트 캘린더 반복 일정 수정")
    public CommonResponse<RepeatCalendarModifyDto.Response> modifyMyRepeatRoomMateCalendar(
            @PathVariable Long id,
            @Valid @RequestBody RepeatCalendarModifyDto.Request request,
            @AuthenticationPrincipal PrincipalDetails details
    ) {
        RepeatCalendarModifyDto.Response response = myRoomMateService.modifyRepeatCalendar(details.getMemberId(), id, request);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/me/calendar/{id}")
    @Operation(summary = "내 룸메이트 캘린더 일정 삭제")
    public CommonResponse<CalendarDto.Response> deleteMyRoomMateCalendar(
            @AuthenticationPrincipal PrincipalDetails details,
            @PathVariable Long id
    ) {
        CalendarDto.Response response = myRoomMateService.deleteCalendar(details.getMemberId(), id);
        return CommonResponse.status(HttpStatus.OK).body(response);
    }
}

