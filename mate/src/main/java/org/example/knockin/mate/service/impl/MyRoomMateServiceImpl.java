package org.example.knockin.mate.service.impl;

import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.event.RoommateDeleteAlarmEvent;
import org.example.knockin.mate.event.MyRoommateUpcomingCalendarListDto;
import org.example.knockin.member.event.MemberChatProfileQueryEvent;
import org.example.knockin.member.event.MemberPrivacyChangeEvent;
import org.example.knockin.member.event.MemberLatestNameQueryEvent;
import org.example.knockin.member.event.MemberNamesQueryEvent;
import org.example.knockin.util.event.SimpleRoommateScoreQueryEvent;
import org.example.knockin.chat.event.ChattingScoreIdsQueryEvent;
import org.example.knockin.chat.event.ChattingScoreQueryEvent;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.CommonErrorCode;
import org.example.knockin.global.exception.MyRoommateErrorCode;
import org.example.knockin.global.util.DateUtils;
import org.example.knockin.mate.dto.*;
import org.example.knockin.mate.dto.MyRoommateCardDto.Response.MyRoommateInfo;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.entity.RoommateScore;
import org.example.knockin.mate.repository.MyRoommateRepository;
import org.example.knockin.member.entity.MemberPrivacyType;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MyRoomMateServiceImpl {
    private final MyRoommateRepository myRoommateRepository;
    private final MyRoommateScoreServiceImpl myRoommateScoreService;
    private final CalendarServiceImpl calendarService;
    private final HouseRuleServiceImpl houseRuleService;
    private final RoommateCategoryServiceImpl roommateCategoryService;
    private final ApplicationEventPublisher eventPublisher;

    public boolean isExistRoomMate(Long memberId) {
        return myRoommateRepository.isExistRoomMate(memberId);
    }

    @Transactional
    public MyRoommate save(RoommateMatchingRequired roommateMatchingRequired) {
        MyRoommate myRoommate = MyRoommate.builder()
                .roommateMatchingRequired(roommateMatchingRequired)
                .isDeleted(false)
                .build();
        MyRoommate savedMyRoommate = myRoommateRepository.save(myRoommate);

        ChattingScoreIdsQueryEvent event = new ChattingScoreIdsQueryEvent(roommateMatchingRequired.getChattingRoomId());
        eventPublisher.publishEvent(event);
        List<RoommateScore> roommateScores = event.getResult().stream().map(chattingScoreId -> RoommateScore.builder()
                        .myRoommate(savedMyRoommate).chattingScoreId(chattingScoreId).build()).toList();

        myRoommateScoreService.saveAll(roommateScores);
        return savedMyRoommate;
    }

    @Transactional(readOnly = true)
    public MyRoommateCardDto.Response findMyRoommate(Long memberId) {
        MyRoommate myRoommate = myRoommateRepository.findWithRequiredByMemberId(memberId).orElseThrow(() -> new BusinessException(MyRoommateErrorCode.NOT_FOUND));
        RoommateMatchingRequired roommateMatchingRequired = myRoommate.getRoommateMatchingRequired();
        Long requesterId = roommateMatchingRequired.getRequesterId();
        Long requesteeId = roommateMatchingRequired.getRequesteeId();

        Long opponentId = getOpponentId(memberId, requesterId, requesteeId);
        ChattingRoomBasicInfoRow basicInfoRow = new MemberChatProfileQueryEvent(opponentId).publish(eventPublisher);
        MyRoommateInfo myRoommateInfo = toMyRoommateInfo(basicInfoRow);

        Long myRoommateId = myRoommate.getId();
        ChattingScoreQueryEvent event = new ChattingScoreQueryEvent(roommateMatchingRequired.getChattingRoomId(), memberId);
        eventPublisher.publishEvent(event);
        Integer score = event.getResult()
                .filter(chatScore -> myRoommateScoreService.findByRoommateIdAndChattingScoreId(myRoommateId, chatScore.id()).isPresent())
                .map(ChattingScoreQueryEvent.Score::score)
                .orElseGet(() -> new SimpleRoommateScoreQueryEvent(memberId, opponentId).publish(eventPublisher));
        Long chatRoomId = roommateMatchingRequired.getChattingRoomId();

        return MyRoommateCardDto.Response.builder()
                .id(myRoommateId)
                .myRoommateInfo(myRoommateInfo)
                .chatRoomId(chatRoomId)
                .score(score)
                .build();
    }

    @Transactional(readOnly = true)
    public MyRoommate findByMyRoommate(Long memberId) {
        return myRoommateRepository.findWithRequiredByMemberId(memberId).orElse(null);
    }

    private Long getOpponentId(Long myId, Long memberId1, Long memberId2) {
        if (Objects.equals(myId, memberId1)) return memberId2;
        if (Objects.equals(myId, memberId2)) return memberId1;
        throw new BusinessException(CommonErrorCode.BAD_REQUEST);
    }

    private MyRoommateInfo toMyRoommateInfo(ChattingRoomBasicInfoRow row) {
        return MyRoommateInfo.builder()
                .memberId(row.memberId())
                .memberName(row.name())
                .memberAge(DateUtils.calculateAge(row.birth()))
                .gender(row.gender())
                .memberProfileImageUrl(row.profileImageUrl())
                .build();
    }

    @Transactional
    public MyRoommateDto.Response deleteMyRoommate(Long id, Long memberId) {
        MyRoommate myRoommate = myRoommateRepository.findWithRequiredByMemberId(memberId).orElseThrow(() -> new BusinessException(MyRoommateErrorCode.NOT_FOUND));
        if (!validateMyRoommate(id, memberId, myRoommate)) throw new BusinessException(CommonErrorCode.BAD_REQUEST);

        RoommateMatchingRequired required = myRoommate.getRoommateMatchingRequired();
        Long receiverId = getOpponentId(memberId, required.getRequesterId(), required.getRequesteeId());
        String senderName = new MemberLatestNameQueryEvent(memberId).publish(eventPublisher);

        myRoommate.softDelete();
        new MemberPrivacyChangeEvent(List.of(required.getRequesterId(), required.getRequesteeId()),
                MemberPrivacyType.PUBLIC).publish(eventPublisher);

        new RoommateDeleteAlarmEvent(receiverId, senderName).publish(eventPublisher);

        return MyRoommateDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    private boolean validateMyRoommate(Long id, Long memberId, MyRoommate myRoommate) {
        if (!Objects.equals(id, myRoommate.getId())) return false;

        Long requesterId = myRoommate.getRoommateMatchingRequired().getRequesterId();
        Long requesteeId = myRoommate.getRoommateMatchingRequired().getRequesteeId();

        return Objects.equals(memberId, requesterId) || (Objects.equals(memberId, requesteeId));
    }

    private MyRoommate findWithRequiredByMemberId(Long memberId) {
        return myRoommateRepository.findWithRequiredByMemberId(memberId)
                .orElseThrow(() -> new BusinessException(MyRoommateErrorCode.NOT_FOUND));
    }

    @Transactional
    public HouseRuleDto.Response saveHouseRule(HouseRuleDto.Request request, Long memberId) {
        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return houseRuleService.save(myRoommate, request, memberId);
    }

    @Transactional(readOnly = true)
    public List<HouseRuleListDto.Response> findHouseRuleList(Long memberId) {
        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return houseRuleService.findList(myRoommate);
    }

    @Transactional
    public HouseRuleDetailDto.Response findHouseRuleDetail(Long memberId, Long houseRuleId) {
        return houseRuleService.findDetail(memberId, houseRuleId);
    }

    @Transactional
    public HouseRuleDto.Response modifyHouseRule(Long memberId, Long houseRuleId, HouseRuleDto.Request request) {
        return houseRuleService.modify(memberId, houseRuleId, request);
    }

    @Transactional
    public HouseRuleDto.Response deleteHouseRule(Long memberId, Long houseRuleId) {
        return houseRuleService.delete(memberId, houseRuleId);
    }

    @Transactional
    public CalendarDto.Response saveBasicCalendar(Long memberId, CalendarDto.Request request) {
        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return calendarService.saveBasic(memberId, myRoommate, request);
    }

    @Transactional
    public RepeatCalendarDto.Response saveRepeatCalendar(Long memberId, RepeatCalendarDto.Request request) {
        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return calendarService.saveRepeat(memberId, myRoommate, request);
    }

    @Transactional
    public MyRoommateDailyCalendarListDto.Response findDailyCalendarList(Long memberId, Integer year, Integer month, Integer day) {
        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return calendarService.findDailyList(myRoommate, year, month, day);
    }

    @Transactional(readOnly = true)
    public MyRoommateUpcomingCalendarListDto.Response findUpcomingCalendarList(Long memberId, LocalDate startDate, LocalDate endDate, int count) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        validateUpcomingDuration(startDate, endDate, today);

        LocalDate from = startDate.isBefore(today) ? today : startDate;
        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return calendarService.findUpcomingList(myRoommate, from, endDate, count);
    }

    private void validateUpcomingDuration(LocalDate startDate, LocalDate endDate, LocalDate today) {
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (days < 1 || days > 14) {
            throw new BusinessException(CommonErrorCode.BAD_REQUEST);
        }
    }

    @Transactional(readOnly = true)
    public MyRoommateUpcomingCalendarListDto.Response findUpcomingCalendarList(Long memberId) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        LocalDate endOfNextWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY)).plusWeeks(1);
        validateUpcomingDuration(today, endOfNextWeek, today);

        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return calendarService.findUpcomingList(myRoommate, today, endOfNextWeek, 3);
    }

    @Transactional(readOnly = true)
    public List<MyRoommateMonthlyCalendarListDto.CalendarDay> findTwoWeekCalendarDays(Long myRoommateId) {
        LocalDate start = LocalDate.now(ZoneId.of("Asia/Seoul"))
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        return calendarService.findCalendarDays(myRoommateId, start, start.plusWeeks(2));
    }

    @Transactional
    public MyRoommateMonthlyCalendarListDto.Response findMyMonthlyCalendarList(Long memberId, Integer year, Integer month) {
        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return calendarService.findMyMonthlyList(myRoommate, year, month);
    }

    @Transactional(readOnly = true)
    public MyRoommateCalendarDetailDto.Response findCalendarDetail(Long requesterId, Long calendarId, Integer year, Integer month, Integer day) {
        LocalDate occurrenceDate = parseOccurrenceDate(year, month, day);
        MyRoommate myRoommate = findWithRequiredByMemberId(requesterId);
        return calendarService.findCalendarDetail(requesterId, myRoommate.getId(), calendarId, occurrenceDate);
    }

    private LocalDate parseOccurrenceDate(Integer year, Integer month, Integer day) {
        if (year == null && month == null && day == null) return null;
        if (year == null || month == null || day == null) throw new BusinessException(CommonErrorCode.BAD_REQUEST);

        try {
            return LocalDate.of(year, month, day);
        } catch (DateTimeException e) {
            throw new BusinessException(CommonErrorCode.BAD_REQUEST);
        }
    }

    @Transactional(readOnly = true)
    public CalendarInfoDto.Response findCategoryInfo(Long myRoommateId) {
        MyRoommate myRoommate = myRoommateRepository.findById(myRoommateId).orElseThrow(() -> new BusinessException(MyRoommateErrorCode.NOT_FOUND));
        RoommateMatchingRequired required = myRoommate.getRoommateMatchingRequired();
        List<Long> memberIds = List.of(required.getRequesteeId(), required.getRequesterId());
        List<CalendarInfoDto.Response.Roommate> roommates = new MemberNamesQueryEvent(memberIds).publish(eventPublisher).stream()
                .map(member -> CalendarInfoDto.Response.Roommate.builder().memberId(member.id().toString()).name(member.name()).build()).toList();
        List<CalendarInfoDto.Response.Category> categories = roommateCategoryService.findRoommateCalendarCategory(myRoommate);
        return CalendarInfoDto.Response.builder().categorys(categories).roomMates(roommates).build();
    }

    @Transactional
    public CalendarEditDto.Response getRoommateCalendarEditForm(Long memberId) {
        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return calendarService.getEditForm(memberId, myRoommate);
    }

    @Transactional
    public CalendarDto.Response modifyCalendar(Long memberId, Long calendarId, CalendarDto.Request request) {
        return calendarService.modifyCalendar(memberId, calendarId, request);
    }

    @Transactional
    public RepeatCalendarModifyDto.Response modifyRepeatCalendar(Long memberId, Long calendarId, RepeatCalendarModifyDto.Request request) {
        MyRoommate myRoommate = findWithRequiredByMemberId(memberId);
        return calendarService.modifyRepeat(memberId, calendarId, myRoommate, request);
    }

    @Transactional
    public CalendarDto.Response deleteCalendar(Long memberId, Long calendarId) {
        return calendarService.delete(memberId, calendarId);
    }

    @Transactional
    public CalendarSaveCategoryDto.Response createCalendarType(CalendarSaveCategoryDto.Request request, Long memberId) {
        roommateCategoryService.save(request, findWithRequiredByMemberId(memberId));
        return CalendarSaveCategoryDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public CalendarDeleteCategoryDto.Response deleteCalendarType(Long categoryId) {
        roommateCategoryService.delete(categoryId);
        return CalendarDeleteCategoryDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }
}
