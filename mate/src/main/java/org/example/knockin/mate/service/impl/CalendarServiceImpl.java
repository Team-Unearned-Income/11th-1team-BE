package org.example.knockin.mate.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MyRoommateErrorCode;
import org.example.knockin.mate.dto.*;
import org.example.knockin.mate.dto.CalendarDto.CalendarInfoDto;
import org.example.knockin.mate.dto.CalendarEditDto.MemberInfo;
import org.example.knockin.mate.dto.MyRoommateCalendarDetailDto.CalendarCategory;
import org.example.knockin.mate.dto.MyRoommateCalendarDetailDto.CalendarMember;
import org.example.knockin.mate.dto.MyRoommateDailyCalendarListDto.CalendarBasicInfo;
import org.example.knockin.mate.dto.RepeatCalendarDto.RepeatCalendarInfo;
import org.example.knockin.mate.dto.RepeatCalendarModifyDto.OriginalCalendar;
import org.example.knockin.mate.entity.*;
import org.example.knockin.mate.dto.DailyCalendarMemberDto;
import org.example.knockin.mate.repository.row.CalendarDetailRow;
import org.example.knockin.mate.repository.row.DailyCalendarRow;
import org.example.knockin.mate.repository.row.MonthlyCalendarRow;
import org.example.knockin.mate.repository.row.RepeatCalendarExcludeRow;
import org.example.knockin.member.event.MemberNamesQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalendarServiceImpl {

    private final RoommateCalendarCategoryServiceImpl roommateCalendarCategoryService;
    private final RoommateCalendarServiceImpl roommateCalendarService;
    private final RoommateCalendarMemberServiceImpl roommateCalendarMemberService;
    private final RepeatRoommateCalendarServiceImpl repeatRoommateCalendarService;
    private final ApplicationEventPublisher eventPublisher;
    private final ExcludeRoommateCalendarServiceImpl excludeRoommateCalendarService;

    @Transactional
    public CalendarDto.Response saveBasic(Long memberId, MyRoommate myRoommate, CalendarDto.Request request) {
        RoommateMatchingRequired roommateMatchingRequired = myRoommate.getRoommateMatchingRequired();
        RoommateCalendarCategory roommateCalendarCategory = roommateCalendarCategoryService.findByIdOrThrowElse(request.getCategoryId());
        RoommateCalendar roommateCalendar = roommateCalendarService.save(myRoommate, memberId, roommateCalendarCategory, request.getCalendar());
        saveCalendarMembers(roommateCalendar, roommateMatchingRequired, request.getMemberIds());
        return CalendarDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    private RoommateCalendarCategory saveCalendarCategory(String name) {
        return roommateCalendarCategoryService.save(name);
    }

    private void saveCalendarMembers(RoommateCalendar calendar, RoommateMatchingRequired required, List<Long> memberIds) {
        validateCalendarMemberIds(memberIds, required);
        roommateCalendarMemberService.saveAll(calendar, memberIds);
    }

    private void validateCalendarMemberIds(List<Long> memberIds, RoommateMatchingRequired required) {
        Long requesterId = required.getRequesterId();
        Long requesteeId = required.getRequesteeId();
        if (memberIds.stream().anyMatch(id -> !Objects.equals(id, requesterId) && !Objects.equals(id, requesteeId))) {
            throw new BusinessException(MyRoommateErrorCode.CALENDER_ACCESS_DENIED);
        }
    }

    @Transactional
    public RepeatCalendarDto.Response saveRepeat(Long memberId, MyRoommate myRoommate, RepeatCalendarDto.Request request) {
        RoommateMatchingRequired roommateMatchingRequired = myRoommate.getRoommateMatchingRequired();
        RoommateCalendarCategory roommateCalendarCategory = roommateCalendarCategoryService.findByIdOrThrowElse(request.getCategoryId());
        RoommateCalendar roommateCalendar = roommateCalendarService.save(myRoommate, memberId, roommateCalendarCategory, request.getCalendar());
        saveCalendarMembers(roommateCalendar, roommateMatchingRequired, request.getMemberIds());
        saveRepeatRoommateCalendar(roommateCalendar, request.getRepeatInfo());
        return RepeatCalendarDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    private RepeatRoommateCalendar saveRepeatRoommateCalendar(RoommateCalendar calendar, RepeatCalendarInfo repeatInfo) {
        return repeatRoommateCalendarService.save(calendar, repeatInfo);
    }

    @Transactional
    public MyRoommateDailyCalendarListDto.Response findDailyList(MyRoommate myRoommate, Integer year, Integer month, Integer day) {
        LocalDate targetDate = LocalDate.of(year, month, day);
        LocalDateTime from = targetDate.atStartOfDay();
        LocalDateTime to = targetDate.plusDays(1).atStartOfDay();
        List<DailyCalendarRow> dailyCalendarList = roommateCalendarService.findDailyCalendarList(myRoommate.getId(), from, to);

        List<Long> calendarIds = dailyCalendarList.stream()
                .map(DailyCalendarRow::calendarId)
                .distinct()
                .toList();
        Map<Long, List<MyRoommateDailyCalendarListDto.CalendarMember>> memberMap = findDailyCalendarMemberMap(calendarIds);

        List<Long> repeatCalendarIds = dailyCalendarList.stream()
                .map(DailyCalendarRow::repeatCalendarId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, Set<LocalDateTime>> excludeMap = findRepeatExcludeMap(repeatCalendarIds);

        List<MyRoommateDailyCalendarListDto.CalendarItem> calendars = dailyCalendarList.stream()
                .flatMap(calendar -> toDailyCalendarItems(calendar, from, to, memberMap, excludeMap).stream())
                .sorted(Comparator
                        .comparing((MyRoommateDailyCalendarListDto.CalendarItem item) -> item.getCalendarBasicInfo().getStartDate())
                        .thenComparing(item -> item.getCalendarBasicInfo().getCalendarId()))
                .toList();

        return MyRoommateDailyCalendarListDto.Response.builder()
                .targetDay(targetDate)
                .calendars(calendars)
                .build();
    }

    private Map<Long, List<MyRoommateDailyCalendarListDto.CalendarMember>> findDailyCalendarMemberMap(List<Long> calendarIds) {
        if (calendarIds.isEmpty()) {
            return Map.of();
        }

        return roommateCalendarMemberService.findDailyCalendarMembers(calendarIds).stream()
                .collect(Collectors.groupingBy(
                        DailyCalendarMemberDto::calendarId,
                        Collectors.mapping(
                                row -> MyRoommateDailyCalendarListDto.CalendarMember.builder()
                                        .memberId(row.memberId())
                                        .name(row.name())
                                        .build(),
                                Collectors.toList()
                        )
                ));
    }

    private Map<Long, Set<LocalDateTime>> findRepeatExcludeMap(List<Long> repeatCalendarIds) {
        if (repeatCalendarIds.isEmpty()) {
            return Map.of();
        }

        return excludeRoommateCalendarService.findRepeatCalendarExcludes(repeatCalendarIds).stream()
                .collect(Collectors.groupingBy(
                        RepeatCalendarExcludeRow::repeatCalendarId,
                        Collectors.mapping(RepeatCalendarExcludeRow::excludeAt, Collectors.toSet())
                ));
    }

    private List<MyRoommateDailyCalendarListDto.CalendarItem> toDailyCalendarItems(
            DailyCalendarRow calendar,
            LocalDateTime from,
            LocalDateTime to,
            Map<Long, List<MyRoommateDailyCalendarListDto.CalendarMember>> memberMap,
            Map<Long, Set<LocalDateTime>> excludeMap
    ) {
        List<MyRoommateDailyCalendarListDto.CalendarMember> members = memberMap.getOrDefault(calendar.calendarId(), Collections.emptyList());
        if (!calendar.isRepeat()) {
            return List.of(toDailyCalendarItem(calendar, calendar.startDate(), calendar.endDate(), members));
        }

        Set<LocalDateTime> excludedStartDates = excludeMap.getOrDefault(calendar.repeatCalendarId(), Collections.emptySet());
        List<MyRoommateDailyCalendarListDto.CalendarItem> calendarItems = new ArrayList<>();
        Duration duration = Duration.between(calendar.startDate(), calendar.endDate());
        LocalDateTime occurrenceStartDate = firstOccurrenceOnOrAfter(
                calendar.startDate(), from.minus(duration).toLocalDate(), calendar.repeatType());

        while (occurrenceStartDate.isBefore(to) && isWithinRepeatEnd(occurrenceStartDate, calendar.repeatEndDate())) {
            LocalDateTime occurrenceEndDate = occurrenceStartDate.plus(duration);
            if (occurrenceEndDate.isAfter(from)
                    && !excludedStartDates.contains(occurrenceStartDate)) {
                calendarItems.add(toDailyCalendarItem(calendar, occurrenceStartDate, occurrenceEndDate, members));
            }
            occurrenceStartDate = firstOccurrenceOnOrAfter(
                    calendar.startDate(), occurrenceStartDate.toLocalDate().plusDays(1), calendar.repeatType());
        }

        return calendarItems;
    }

    private MyRoommateDailyCalendarListDto.CalendarItem toDailyCalendarItem(
            DailyCalendarRow calendar,
            LocalDateTime startDate,
            LocalDateTime endDate,
            List<MyRoommateDailyCalendarListDto.CalendarMember> members
    ) {
        CalendarBasicInfo calendarBasicInfo = CalendarBasicInfo.builder()
                .calendarId(calendar.calendarId())
                .title(calendar.title())
                .isAllDay(RoommateCalendar.isAllDay(startDate, endDate))
                .startDate(startDate)
                .endDate(endDate)
                .repeatType(calendar.repeatType())
                .build();

        MyRoommateDailyCalendarListDto.CalendarCategory dailyCalendarCategory = MyRoommateDailyCalendarListDto.CalendarCategory.builder()
                .categoryId(calendar.categoryId())
                .name(calendar.categoryName())
                .color(calendar.categoryColor())
                .build();

        return MyRoommateDailyCalendarListDto.CalendarItem.builder()
                .calendarBasicInfo(calendarBasicInfo)
                .calendarMembers(members)
                .calendarCategory(dailyCalendarCategory)
                .build();
    }

    // 최초 일정 시작일과 기준일을 비교한 뒤 반복 유형에 따라 다음 회차를 계산
    private LocalDateTime firstOccurrenceOnOrAfter(LocalDateTime seriesStart, LocalDate date, RepeatType repeatType) {
        long daysSinceStart = ChronoUnit.DAYS.between(seriesStart.toLocalDate(), date);
        if (daysSinceStart <= 0) {
            return seriesStart;
        }
        return switch (repeatType) {
            case WEEKLY -> seriesStart.plusWeeks(Math.ceilDiv(daysSinceStart, 7));
            case BI_WEEKLY -> seriesStart.plusWeeks(Math.ceilDiv(daysSinceStart, 14) * 2);
            case MONTHLY -> firstMonthlyOccurrence(seriesStart, date);
        };
    }

    // 최초 일정의 일자를 고정하고, 기준일이 속한 달부터 조회
    private LocalDateTime firstMonthlyOccurrence(LocalDateTime seriesStart, LocalDate date) {
        int dayOfMonth = seriesStart.getDayOfMonth();
        YearMonth month = YearMonth.from(date);
        if (date.getDayOfMonth() > dayOfMonth) {
            month = month.plusMonths(1);
        }
        while (!month.isValidDay(dayOfMonth)) {
            month = month.plusMonths(1);
        }
        return month.atDay(dayOfMonth).atTime(seriesStart.toLocalTime());
    }

    private boolean isWithinRepeatEnd(LocalDateTime occurrenceStart, @Nullable LocalDateTime repeatEnd) {
        return repeatEnd == null || !occurrenceStart.isAfter(repeatEnd);
    }

    @Transactional
    public MyRoommateMonthlyCalendarListDto.Response findMyMonthlyList(MyRoommate myRoommate, Integer year, Integer month) {
        YearMonth targetMonth = targetMonth(year, month);
        LocalDateTime from = targetMonth.atDay(1).atStartOfDay();
        LocalDateTime to = targetMonth.plusMonths(1).atDay(1).atStartOfDay();
        List<MonthlyCalendarRow> calendarCandidates = roommateCalendarService.findMonthlyCalendarList(myRoommate.getId(), from, to);

        List<Long> repeatCalendarIds = calendarCandidates.stream()
                .map(MonthlyCalendarRow::repeatCalendarId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, Set<LocalDateTime>> excludeMap = findRepeatExcludeMap(repeatCalendarIds);

        Set<LocalDate> existingDates = findExistingDates(calendarCandidates, from, to, excludeMap);
        List<MyRoommateMonthlyCalendarListDto.CalendarDay> calendarDays = targetMonthDays(targetMonth).stream()
                .map(targetDate -> MyRoommateMonthlyCalendarListDto.CalendarDay.builder()
                        .targetDate(targetDate)
                        .exists(existingDates.contains(targetDate))
                        .build())
                .toList();

        return MyRoommateMonthlyCalendarListDto.Response.builder()
                .targetMonth(targetMonth)
                .calendarDays(calendarDays)
                .build();
    }

    private YearMonth targetMonth(Integer year, Integer month) {
        YearMonth now = YearMonth.now();
        return YearMonth.of(
                year != null ? year : now.getYear(),
                month != null ? month : now.getMonthValue()
        );
    }

    private List<LocalDate> targetMonthDays(YearMonth targetMonth) {
        return IntStream.rangeClosed(1, targetMonth.lengthOfMonth())
                .mapToObj(targetMonth::atDay)
                .toList();
    }

    private Set<LocalDate> findExistingDates(
            List<MonthlyCalendarRow> calendarCandidates,
            LocalDateTime from,
            LocalDateTime to,
            Map<Long, Set<LocalDateTime>> excludeMap
    ) {
        Set<LocalDate> existingDates = new HashSet<>();
        calendarCandidates.forEach(calendar -> addExistingDates(calendar, from, to, excludeMap, existingDates));
        return existingDates;
    }

    private void addExistingDates(
            MonthlyCalendarRow calendar,
            LocalDateTime from,
            LocalDateTime to,
            Map<Long, Set<LocalDateTime>> excludeMap,
            Set<LocalDate> existingDates
    ) {
        if (!calendar.isRepeat()) {
            addOverlappedDates(calendar.startDate(), calendar.endDate(), from, to, existingDates);
            return;
        }

        Set<LocalDateTime> excludedStartDates = excludeMap.getOrDefault(calendar.repeatCalendarId(), Collections.emptySet());
        Duration duration = Duration.between(calendar.startDate(), calendar.endDate());
        LocalDateTime occurrenceStartDate = firstOccurrenceOnOrAfter(
                calendar.startDate(), from.minus(duration).toLocalDate(), calendar.repeatType());

        while (occurrenceStartDate.isBefore(to) && isWithinRepeatEnd(occurrenceStartDate, calendar.repeatEndDate())) {
            LocalDateTime occurrenceEndDate = occurrenceStartDate.plus(duration);
            if (!excludedStartDates.contains(occurrenceStartDate)) {
                addOverlappedDates(occurrenceStartDate, occurrenceEndDate, from, to, existingDates);
            }
            occurrenceStartDate = firstOccurrenceOnOrAfter(
                    calendar.startDate(), occurrenceStartDate.toLocalDate().plusDays(1), calendar.repeatType());
        }
    }

    private void addOverlappedDates(
            LocalDateTime startDate,
            LocalDateTime endDate,
            LocalDateTime from,
            LocalDateTime to,
            Set<LocalDate> existingDates
    ) {
        from.toLocalDate()
                .datesUntil(to.toLocalDate())
                .filter(date -> isOverlapping(startDate, endDate, date))
                .forEach(existingDates::add);
    }

    private boolean isOverlapping(LocalDateTime startDate, LocalDateTime endDate, LocalDate targetDate) {
        LocalDateTime dayStart = targetDate.atStartOfDay();
        LocalDateTime dayEnd = targetDate.plusDays(1).atStartOfDay();
        return endDate.isAfter(dayStart) && startDate.isBefore(dayEnd);
    }

    public MyRoommateCalendarDetailDto.Response findCalendarDetail(Long requesterMemberId, Long myRoommateId, Long calendarId, @Nullable LocalDate occurrenceDate) {
        CalendarDetailRow calendarDetailRow = roommateCalendarService.findDetailOrThrow(myRoommateId, calendarId);
        LocalDateTime startDate = resolveDetailStartDate(calendarDetailRow, occurrenceDate);
        Duration duration = Duration.between(calendarDetailRow.startDate(), calendarDetailRow.endDate());

        List<RoommateCalendarMember> roommateCalendarMembers = roommateCalendarMemberService.findByRoommateCalendarId(calendarId);
        List<MemberWithNameRow> memberInfoRow = findMemberInfo(roommateCalendarMembers);

        MyRoommateCalendarDetailDto.CalendarBasicInfo calendarBasicInfo = MyRoommateCalendarDetailDto.CalendarBasicInfo.builder()
                .calendarId(calendarDetailRow.calendarId())
                .title(calendarDetailRow.title())
                .contents(calendarDetailRow.contents())
                .isAllDay(RoommateCalendar.isAllDay(calendarDetailRow.startDate(), calendarDetailRow.endDate()))
                .startDate(startDate)
                .endDate(startDate.plus(duration))
                .repeatType(calendarDetailRow.repeatType())
                .build();

        List<CalendarMember> calendarMembers = memberInfoRow.stream()
                .map(this::mapToDetailDto)
                .toList();

        CalendarCategory calendarCategory = CalendarCategory.builder()
                .categoryId(calendarDetailRow.categoryId())
                .name(calendarDetailRow.categoryName())
                .color(calendarDetailRow.categoryColor())
                .build();

        boolean permissions = requesterMemberId.equals(calendarDetailRow.memberId());

        return MyRoommateCalendarDetailDto.Response.builder()
                .calendarBasicInfo(calendarBasicInfo)
                .calendarMembers(calendarMembers)
                .calendarCategory(calendarCategory)
                .permission(permissions)
                .build();
    }

    private LocalDateTime resolveDetailStartDate(CalendarDetailRow calendar, @Nullable LocalDate occurrenceDate) {
        if (!calendar.isRepeat()) return calendar.startDate();

        LocalDate targetDate = occurrenceDate == null ? calendar.startDate().toLocalDate() : occurrenceDate;
        LocalDateTime occurrenceStart = firstOccurrenceOnOrAfter(calendar.startDate(), targetDate, calendar.repeatType());
        if (!occurrenceStart.toLocalDate().equals(targetDate) || !isWithinRepeatEnd(occurrenceStart, calendar.repeatEndDate())) {
            throw new BusinessException(MyRoommateErrorCode.CALENDER_NOT_FOUND);
        }

        Set<LocalDateTime> excludedStartDates = findRepeatExcludeMap(List.of(calendar.repeatCalendarId())).getOrDefault(calendar.repeatCalendarId(), Set.of());
        if (excludedStartDates.contains(occurrenceStart)) {
            throw new BusinessException(MyRoommateErrorCode.CALENDER_NOT_FOUND);
        }
        return occurrenceStart;
    }

    private List<MemberWithNameRow> findMemberInfo(List<RoommateCalendarMember> roommateCalendarMembers) {
        List<Long> ids = roommateCalendarMembers.stream()
                .map(RoommateCalendarMember::getMemberId)
                .toList();

        return ids.isEmpty() ? List.of() : new MemberNamesQueryEvent(ids).publish(eventPublisher);
    }

    private MyRoommateCalendarDetailDto.CalendarMember mapToDetailDto(MemberWithNameRow row) {
        return CalendarMember.builder()
                .memberId(row.id())
                .name(row.name())
                .build();
    }

    //TODO: 반복 일정 설정값 전달, 권한 체크, 응답에 기존값 포함
    @Transactional
    public CalendarEditDto.Response getEditForm(Long memberId, MyRoommate myRoommate) {
        RoommateMatchingRequired roommateMatchingRequired = myRoommate.getRoommateMatchingRequired();
        List<MemberInfo> memberInfos = findAllMemberInfo(memberId, roommateMatchingRequired);
        List<String> categoryNames = findCategoryNames();
        return CalendarEditDto.Response.builder()
                .repeatType(List.of(RepeatType.values()))
                .members(memberInfos)
                .categoryNames(categoryNames)
                .build();
    }

    private List<MemberInfo> findAllMemberInfo(Long myId, RoommateMatchingRequired roommateMatchingRequired) {
        List<Long> ids = List.of(roommateMatchingRequired.getRequesterId(), roommateMatchingRequired.getRequesteeId());
        List<MemberWithNameRow> rows = new MemberNamesQueryEvent(ids).publish(eventPublisher);
        return rows.stream()
                .map(row -> toEditDto(myId, row))
                .toList();
    }

    private MemberInfo toEditDto(Long myId, MemberWithNameRow row) {
        return MemberInfo.builder()
                .memberId(row.id())
                .name(row.name())
                .isMe(Objects.equals(myId, row.id()))
                .build();
    }

    // TODO: 스펙 확정 후 수정
    public List<String> findCategoryNames() {
        return List.of("청소", "공과금", "기타");
    }

    @Transactional
    public CalendarDto.Response modifyCalendar(Long memberId, Long calendarId, CalendarDto.Request request) {
        RoommateCalendar roommateCalendar = roommateCalendarService.findByIdOrThrow(calendarId);

        if (!roommateCalendar.isOwner(memberId)) {
            throw new BusinessException(MyRoommateErrorCode.CALENDER_ACCESS_DENIED);
        }

        roommateCalendar.modify(request.getCalendar());
        modifyCalendarCategory(roommateCalendar, request.getCategoryName());
        modifyCalendarMember(roommateCalendar, request.getMemberIds());

        return CalendarDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    // TODO: 스펙 확정 후 수정
    private void modifyCalendarCategory(RoommateCalendar calendar, String categoryName) {
        RoommateCalendarCategory roommateCalendarCategory = calendar.getRoommateCalendarCategory();
        roommateCalendarCategory.rename(categoryName);
    }

    private void modifyCalendarMember(RoommateCalendar calendar, List<Long> requestMemberIds) {
        validateCalendarMemberIds(requestMemberIds, calendar.getMyRoommate().getRoommateMatchingRequired());

        List<RoommateCalendarMember> calendarMembers = roommateCalendarMemberService.findByRoommateCalendar(calendar);
        List<Long> existingMemberIds = calendarMembers.stream().map(RoommateCalendarMember::getMemberId).toList();

        Set<Long> existingIdSet = new HashSet<>(existingMemberIds);
        Set<Long> requestIdSet = new HashSet<>(requestMemberIds);

        List<Long> memberIdsToAdd = requestMemberIds.stream()
                .filter(id -> !existingIdSet.contains(id))
                .toList();

        List<Long> idsToRemove = existingMemberIds.stream()
                .filter(id -> !requestIdSet.contains(id))
                .toList();

        roommateCalendarMemberService.saveAll(calendar, memberIdsToAdd);
        idsToRemove.forEach(memberId -> deleteCalendarMember(calendar.getId(), memberId));
    }

    private void deleteCalendarMember(Long roommateCalendarId, Long memberId) {
        roommateCalendarMemberService.deleteByCalendarIdAndMemberId(roommateCalendarId, memberId);
    }

    @Transactional
    public RepeatCalendarModifyDto.Response modifyRepeat(Long memberId, Long calendarId, MyRoommate myRoommate, RepeatCalendarModifyDto.Request request) {
        RoommateCalendar calendar = roommateCalendarService.findByIdOrThrow(calendarId);
        if (!calendar.isOwner(memberId)) throw new BusinessException(MyRoommateErrorCode.CALENDER_ACCESS_DENIED);

        RepeatRoommateCalendar repeatCalendar = repeatRoommateCalendarService.findOneByRoommateCalendarOrThrow(calendar);

        RepeatCalendarModifyType modifyType = request.getModifyType();
        switch (modifyType) {
            case THIS -> modifyOnlyThisRepeatCalendar(memberId, myRoommate, repeatCalendar, request);
            case THIS_AND_FOLLOWING -> modifyThisAndFollowingRepeatCalendar(memberId, myRoommate, repeatCalendar, request);
            case ALL -> modifyAllRepeatCalendar(calendar, repeatCalendar, request);
        }

        return RepeatCalendarModifyDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    private void modifyOnlyThisRepeatCalendar(Long memberId, MyRoommate myRoommate, RepeatRoommateCalendar repeatCalendar, RepeatCalendarModifyDto.Request request) {
        RoommateMatchingRequired roommateMatchingRequired = myRoommate.getRoommateMatchingRequired();
        RoommateCalendarCategory roommateCalendarCategory = saveCalendarCategory(request.getCategoryName());
        RoommateCalendar newCalendar = roommateCalendarService.save(myRoommate, memberId, roommateCalendarCategory, request.getCalendar());
        saveCalendarMembers(newCalendar, roommateMatchingRequired, request.getMemberIds());
        excludeRoommateCalendarService.save(repeatCalendar, request.getOriginalCalendar().getStartDate());
    }

    private void modifyThisAndFollowingRepeatCalendar(Long memberId, MyRoommate myRoommate, RepeatRoommateCalendar repeatCalendar, RepeatCalendarModifyDto.Request request) {
        LocalDateTime updatedEndDate = previousOccurrenceEndDate(request.getOriginalCalendar(), repeatCalendar.getRepeatType());
        repeatCalendar.modify(updatedEndDate, repeatCalendar.getRepeatType());

        RoommateCalendarCategory category = saveCalendarCategory(request.getCategoryName());
        RoommateCalendar newCalendar = roommateCalendarService.save(myRoommate, memberId, category, request.getCalendar());
        saveCalendarMembers(newCalendar, myRoommate.getRoommateMatchingRequired(), request.getMemberIds());

        saveRepeatRoommateCalendar(newCalendar, request.getRepeatInfo());
    }

    private void modifyAllRepeatCalendar(RoommateCalendar calendar, RepeatRoommateCalendar repeatCalendar, RepeatCalendarModifyDto.Request request) {
        CalendarInfoDto calendarInfo = applyOriginalOccurrenceDelta(calendar, request);
        calendar.modify(calendarInfo);
        modifyCalendarCategory(calendar, request.getCategoryName());
        modifyCalendarMember(calendar, request.getMemberIds());

        RepeatCalendarInfo repeatInfo = request.getRepeatInfo();
        repeatCalendar.modify(repeatInfo.getEndDate(), repeatInfo.getRepeatType());
    }

    private CalendarInfoDto applyOriginalOccurrenceDelta(RoommateCalendar calendar, RepeatCalendarModifyDto.Request request) {
        OriginalCalendar originalCalendarDto = request.getOriginalCalendar();
        CalendarInfoDto calendarDto = request.getCalendar();

        Duration startDelta = Duration.between(originalCalendarDto.getStartDate(), calendarDto.getStartDate());
        Duration endDelta = Duration.between(originalCalendarDto.getEndDate(), calendarDto.getEndDate());

        return CalendarInfoDto.builder()
                .myRoommateId(calendarDto.getMyRoommateId())
                .title(calendarDto.getTitle())
                .contents(calendarDto.getContents())
                .startDate(calendar.getStartDate().plus(startDelta))
                .endDate(calendar.getEndDate().plus(endDelta))
                .build();
    }

    private LocalDateTime previousOccurrenceEndDate(OriginalCalendar originalCalendar, RepeatType repeatType) {
        Duration duration = Duration.between(originalCalendar.getStartDate(), originalCalendar.getEndDate());
        LocalDateTime previousStartDate = switch (repeatType) {
            case WEEKLY -> originalCalendar.getStartDate().minusWeeks(1);
            case BI_WEEKLY -> originalCalendar.getStartDate().minusWeeks(2);
            case MONTHLY -> originalCalendar.getStartDate().minusMonths(1);
        };
        return previousStartDate.plus(duration);
    }

    @Transactional
    public CalendarDto.Response delete(Long memberId, Long calendarId) {
        RoommateCalendar calendar = roommateCalendarService.findByIdOrThrow(calendarId);

        if (!calendar.isOwner(memberId)) {
            throw new BusinessException(MyRoommateErrorCode.CALENDER_ACCESS_DENIED);
        }

        calendar.softDelete();
        return CalendarDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }
}
