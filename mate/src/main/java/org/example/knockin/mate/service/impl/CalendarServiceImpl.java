package org.example.knockin.mate.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.CommonErrorCode;
import org.example.knockin.global.exception.MyRoommateErrorCode;
import org.example.knockin.mate.dto.*;
import org.example.knockin.mate.dto.CalendarDto.CalendarInfoDto;
import org.example.knockin.mate.dto.CalendarEditDto.MemberInfo;
import org.example.knockin.mate.dto.MyRoommateCalendarDetailDto.CalendarCategory;
import org.example.knockin.mate.dto.MyRoommateCalendarDetailDto.CalendarMember;
import org.example.knockin.mate.dto.MyRoommateDailyCalendarListDto.CalendarBasicInfo;
import org.example.knockin.mate.dto.MyRoommateMonthlyCalendarListDto.CalendarDay;
import org.example.knockin.mate.dto.RepeatCalendarDto.RepeatCalendarInfo;
import org.example.knockin.mate.dto.RepeatCalendarModifyDto.OriginalCalendar;
import org.example.knockin.mate.entity.*;
import org.example.knockin.mate.event.DailyCalendarMemberDto;
import org.example.knockin.mate.event.MyRoommateUpcomingCalendarListDto;
import org.example.knockin.mate.repository.row.CalendarBasicRow;
import org.example.knockin.mate.repository.row.CalendarDetailRow;
import org.example.knockin.mate.repository.row.DailyCalendarRow;
import org.example.knockin.mate.repository.row.MonthlyCalendarRow;
import org.example.knockin.mate.repository.row.RepeatCalendarExcludeRow;
import org.example.knockin.mate.repository.row.UpcomingCalendarRow;
import org.example.knockin.mate.service.model.CalendarOccurrence;
import org.example.knockin.mate.service.model.CalendarOccurrenceShift;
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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalendarServiceImpl {

    private static final Comparator<CalendarOccurrence<?>> OCCURRENCE_ORDER =
            Comparator.comparing((CalendarOccurrence<?> occurrence) -> occurrence.startDate())
                    .thenComparing(occurrence -> occurrence.row().calendarId());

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

    private <R extends CalendarBasicRow> List<CalendarOccurrence<R>> findOccurrences(List<R> rows, LocalDateTime from, LocalDateTime to) {
        List<Long> repeatCalendarIds = rows.stream()
                .map(CalendarBasicRow::repeatCalendarId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return resolveOccurrences(rows, from, to, findRepeatExcludeMap(repeatCalendarIds));
    }

    private <R extends CalendarBasicRow> List<CalendarOccurrence<R>> resolveOccurrences(
            List<R> rows,
            LocalDateTime from,
            LocalDateTime to,
            Map<Long, Set<LocalDateTime>> excludeMap
    ) {
        List<CalendarOccurrence<R>> occurrences = new ArrayList<>();
        for (R row : rows) {
            if (!row.isRepeat()) {
                CalendarOccurrence<R> occurrence = new CalendarOccurrence<>(row, row.startDate(), row.endDate());
                if (occurrence.overlaps(from, to)) {
                    occurrences.add(occurrence);
                }
                continue;
            }

            Set<LocalDateTime> excludedStarts = excludeMap.getOrDefault(row.repeatCalendarId(), Set.of());
            Duration duration = Duration.between(row.startDate(), row.endDate());
            // 조회 시작 전에 시작해 조회 기간까지 이어지는 회차도 포함한다.
            LocalDateTime start = firstOccurrenceOnOrAfter(row.startDate(), from.minus(duration).toLocalDate(), row.repeatType());
            while (start.isBefore(to) && isWithinRepeatEnd(start, row.repeatEndDate())) {
                CalendarOccurrence<R> occurrence = new CalendarOccurrence<>(row, start, start.plus(duration));
                if (!excludedStarts.contains(start) && occurrence.overlaps(from, to)) {
                    occurrences.add(occurrence);
                }
                start = firstOccurrenceOnOrAfter(row.startDate(), start.toLocalDate().plusDays(1), row.repeatType());
            }
        }
        return occurrences;
    }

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
    public MyRoommateDailyCalendarListDto.Response findDailyList(MyRoommate myRoommate, Integer year, Integer month, Integer day) {
        LocalDate targetDate = LocalDate.of(year, month, day);
        LocalDateTime from = targetDate.atStartOfDay();
        LocalDateTime to = targetDate.plusDays(1).atStartOfDay();
        List<DailyCalendarRow> rows = roommateCalendarService.findDailyCalendarList(myRoommate.getId(), from, to);
        List<CalendarOccurrence<DailyCalendarRow>> occurrences = findOccurrences(rows, from, to);

        Map<Long, List<DailyCalendarMemberDto>> memberMap = findCalendarMemberMap(occurrences);

        List<MyRoommateDailyCalendarListDto.CalendarItem> calendars = occurrences.stream()
                .sorted(OCCURRENCE_ORDER)
                .map(occurrence -> toDailyCalendarItem(
                        occurrence, memberMap.getOrDefault(occurrence.row().calendarId(), List.of())))
                .toList();

        return MyRoommateDailyCalendarListDto.Response.builder()
                .targetDay(targetDate)
                .calendars(calendars)
                .build();
    }

    private Map<Long, List<DailyCalendarMemberDto>> findCalendarMemberMap(List<? extends CalendarOccurrence<?>> occurrences) {
        List<Long> calendarIds = occurrences.stream()
                .map(occurrence -> occurrence.row().calendarId())
                .distinct()
                .toList();
        if (calendarIds.isEmpty()) {
            return Map.of();
        }

        return roommateCalendarMemberService.findDailyCalendarMembers(calendarIds).stream()
                .collect(Collectors.groupingBy(DailyCalendarMemberDto::calendarId));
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

    private MyRoommateDailyCalendarListDto.CalendarItem toDailyCalendarItem(
            CalendarOccurrence<DailyCalendarRow> occurrence, List<DailyCalendarMemberDto> members
    ) {
        DailyCalendarRow calendar = occurrence.row();
        CalendarBasicInfo calendarBasicInfo = CalendarBasicInfo.builder()
                .calendarId(calendar.calendarId())
                .title(calendar.title())
                .isAllDay(occurrence.isAllDay())
                .startDate(occurrence.startDate())
                .endDate(occurrence.endDate())
                .repeatType(calendar.repeatType())
                .build();

        MyRoommateDailyCalendarListDto.CalendarCategory dailyCalendarCategory = MyRoommateDailyCalendarListDto.CalendarCategory.builder()
                .categoryId(calendar.categoryId())
                .name(calendar.categoryName())
                .color(calendar.categoryColor())
                .build();

        return MyRoommateDailyCalendarListDto.CalendarItem.builder()
                .calendarBasicInfo(calendarBasicInfo)
                .calendarMembers(members.stream()
                        .map(member -> new MyRoommateDailyCalendarListDto.CalendarMember(member.memberId(), member.name()))
                        .toList())
                .calendarCategory(dailyCalendarCategory)
                .build();
    }

    @Transactional
    public MyRoommateMonthlyCalendarListDto.Response findMyMonthlyList(MyRoommate myRoommate, Integer year, Integer month) {
        YearMonth targetMonth = targetMonth(year, month);
        LocalDate start = targetMonth.atDay(1);
        return MyRoommateMonthlyCalendarListDto.Response.builder()
                .targetMonth(targetMonth)
                .calendarDays(findCalendarDays(myRoommate.getId(), start, start.plusMonths(1)))
                .build();
    }

    public List<CalendarDay> findCalendarDays(Long myRoommateId, LocalDate start, LocalDate endExclusive) {
        LocalDateTime from = start.atStartOfDay();
        LocalDateTime to = endExclusive.atStartOfDay();
        List<MonthlyCalendarRow> rows = roommateCalendarService.findMonthlyCalendarList(myRoommateId, from, to);
        List<CalendarOccurrence<MonthlyCalendarRow>> occurrences = findOccurrences(rows, from, to);

        Map<LocalDate, Set<String>> colorsByDate = findExistingDates(occurrences, from, to);
        return start.datesUntil(endExclusive)
                .map(targetDate -> CalendarDay.builder()
                        .targetDate(targetDate)
                        .exists(colorsByDate.containsKey(targetDate))
                        .colors(List.copyOf(colorsByDate.getOrDefault(targetDate, Set.of())))
                        .build())
                .toList();
    }

    private YearMonth targetMonth(Integer year, Integer month) {
        YearMonth now = YearMonth.now();
        return YearMonth.of(
                year != null ? year : now.getYear(),
                month != null ? month : now.getMonthValue()
        );
    }

    private Map<LocalDate, Set<String>> findExistingDates(
            List<CalendarOccurrence<MonthlyCalendarRow>> occurrences,
            LocalDateTime from,
            LocalDateTime to
    ) {
        Map<LocalDate, Set<String>> colorsByDate = new HashMap<>();
        for (CalendarOccurrence<MonthlyCalendarRow> occurrence : occurrences) {
            LocalDateTime start = occurrence.startDate();
            LocalDate firstDay = start.isBefore(from) ? from.toLocalDate() : start.toLocalDate();
            LocalDateTime end = occurrence.endExclusive();
            LocalDateTime endExclusive = end.isAfter(to) ? to : end;
            String color = occurrence.row().color();
            for (LocalDate date = firstDay; date.atStartOfDay().isBefore(endExclusive); date = date.plusDays(1)) {
                // 색상 매핑이 없는 일정도 날짜 키를 남겨 존재 여부를 표시한다.
                Set<String> colors = colorsByDate.computeIfAbsent(date, ignored -> new LinkedHashSet<>());
                if (color != null) {
                    colors.add(color);
                }
            }
        }
        return colorsByDate;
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
                .isAllDay(calendarDetailRow.isAllDay())
                .startDate(startDate)
                .endDate(startDate.plus(duration))
                .repeatType(calendarDetailRow.repeatType())
                .repeatEndDate(calendarDetailRow.repeatEndDate())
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

    @Transactional
    public MyRoommateUpcomingCalendarListDto.Response findUpcomingList(MyRoommate myRoommate, LocalDate startDate, LocalDate endDate, int count) {
        LocalDateTime from = startDate.atStartOfDay();
        LocalDateTime to = endDate.plusDays(1).atStartOfDay();
        List<UpcomingCalendarRow> rows = roommateCalendarService.findUpcomingCalendarList(myRoommate.getId(), from, to);
        List<CalendarOccurrence<UpcomingCalendarRow>> upcoming = findOccurrences(rows, from, to).stream()
                .filter(occurrence -> !occurrence.startDate().isBefore(from))
                .sorted(OCCURRENCE_ORDER)
                .limit(count)
                .toList();

        Map<Long, List<DailyCalendarMemberDto>> memberMap = findCalendarMemberMap(upcoming);
        List<MyRoommateUpcomingCalendarListDto.CalendarItem> calendars = upcoming.stream()
                .map(occurrence -> toUpcomingCalendarItem(
                        occurrence, memberMap.getOrDefault(occurrence.row().calendarId(), List.of())))
                .toList();
        return new MyRoommateUpcomingCalendarListDto.Response(calendars);
    }

    private MyRoommateUpcomingCalendarListDto.CalendarItem toUpcomingCalendarItem(CalendarOccurrence<UpcomingCalendarRow> occurrence, List<DailyCalendarMemberDto> members) {
        UpcomingCalendarRow calendar = occurrence.row();
        return MyRoommateUpcomingCalendarListDto.CalendarItem.builder()
                .calendarId(calendar.calendarId())
                .title(calendar.title())
                .targetDate(occurrence.startDate().toLocalDate())
                .categoryColor(calendar.categoryColor())
                .calendarMembers(members)
                .build();
    }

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
        RoommateCalendar roommateCalendar = roommateCalendarService.findByIdForUpdateOrThrow(calendarId);

        if (!roommateCalendar.isOwner(memberId)) {
            throw new BusinessException(MyRoommateErrorCode.CALENDER_ACCESS_DENIED);
        }

        RoommateCalendarCategory category = roommateCalendarCategoryService.findForRoommateOrThrow(
                request.getCategoryId(), roommateCalendar.getMyRoommate());
        // Existing series must use the endpoint that specifies the edit scope.
        if (repeatRoommateCalendarService.exists(roommateCalendar)) {
            throw new BusinessException(CommonErrorCode.BAD_REQUEST);
        }
        validateEdit(request.getCalendar(), request.getRepeatInfo());
        roommateCalendar.modify(request.getCalendar());
        roommateCalendar.changeCategory(category);
        modifyCalendarMember(roommateCalendar, request.getMemberIds());
        if (request.getRepeatInfo() != null) {
            saveRepeatRoommateCalendar(roommateCalendar, request.getRepeatInfo());
        }

        return CalendarDto.Response.builder().updatedAt(LocalDateTime.now()).build();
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
        RoommateCalendar calendar = roommateCalendarService.findByIdForUpdateOrThrow(calendarId);
        if (!calendar.isOwner(memberId) || !calendar.getMyRoommate().getId().equals(myRoommate.getId())) {
            throw new BusinessException(MyRoommateErrorCode.CALENDER_ACCESS_DENIED);
        }
        RoommateCalendarCategory category = roommateCalendarCategoryService.findForRoommateOrThrow(
                request.getCategoryId(), calendar.getMyRoommate());

        RepeatRoommateCalendar repeatCalendar = repeatRoommateCalendarService.findOneByRoommateCalendarOrThrow(calendar);

        RepeatCalendarModifyType modifyType = request.getModifyType();
        validateOriginalOccurrence(calendar, repeatCalendar, request.getOriginalCalendar());
        validateEdit(request.getCalendar(), modifyType == RepeatCalendarModifyType.THIS ? null : request.getRepeatInfo());
        // Older clients may omit the flag; splitting a series must retain its stored value.
        if (request.getCalendar().getIsAllDay() == null) {
            request.getCalendar().setIsAllDay(calendar.getIsAllDay());
        }
        switch (modifyType) {
            case THIS -> modifyOnlyThisRepeatCalendar(memberId, myRoommate, repeatCalendar, request, category);
            case THIS_AND_FOLLOWING -> modifyThisAndFollowingRepeatCalendar(memberId, myRoommate, repeatCalendar, request, category);
            case ALL -> modifyAllRepeatCalendar(calendar, repeatCalendar, request, category);
        }

        return RepeatCalendarModifyDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    private void modifyOnlyThisRepeatCalendar(Long memberId, MyRoommate myRoommate, RepeatRoommateCalendar repeatCalendar, RepeatCalendarModifyDto.Request request, RoommateCalendarCategory category) {
        RoommateMatchingRequired roommateMatchingRequired = myRoommate.getRoommateMatchingRequired();
        RoommateCalendar newCalendar = roommateCalendarService.save(myRoommate, memberId, category, request.getCalendar());
        saveCalendarMembers(newCalendar, roommateMatchingRequired, request.getMemberIds());
        excludeRoommateCalendarService.save(repeatCalendar, request.getOriginalCalendar().getStartDate());
    }

    private void modifyThisAndFollowingRepeatCalendar(Long memberId, MyRoommate myRoommate, RepeatRoommateCalendar repeatCalendar, RepeatCalendarModifyDto.Request request, RoommateCalendarCategory category) {
        LocalDateTime updatedEndDate = previousOccurrenceEndDate(request.getOriginalCalendar(), repeatCalendar.getRepeatType());
        repeatCalendar.modify(updatedEndDate, repeatCalendar.getRepeatType());

        RoommateCalendar newCalendar = roommateCalendarService.save(myRoommate, memberId, category, request.getCalendar());
        saveCalendarMembers(newCalendar, myRoommate.getRoommateMatchingRequired(), request.getMemberIds());

        if (request.getRepeatInfo() != null) {
            RepeatRoommateCalendar newRepeat = saveRepeatRoommateCalendar(newCalendar, request.getRepeatInfo());
            excludeRoommateCalendarService.moveFollowing(repeatCalendar, newRepeat,
                    request.getOriginalCalendar().getStartDate(), occurrenceShift(repeatCalendar, request));
        }
    }

    private void modifyAllRepeatCalendar(RoommateCalendar calendar, RepeatRoommateCalendar repeatCalendar, RepeatCalendarModifyDto.Request request, RoommateCalendarCategory category) {
        CalendarOccurrenceShift shift = occurrenceShift(repeatCalendar, request);
        CalendarInfoDto calendarInfo = request.getRepeatInfo() == null
                ? request.getCalendar() : applyOriginalOccurrenceDelta(calendar, request, shift, repeatCalendar.getRepeatType());
        calendar.modify(calendarInfo);
        calendar.changeCategory(category);
        modifyCalendarMember(calendar, request.getMemberIds());

        RepeatCalendarInfo repeatInfo = request.getRepeatInfo();
        if (repeatInfo == null) {
            excludeRoommateCalendarService.deleteAll(repeatCalendar);
            repeatRoommateCalendarService.delete(repeatCalendar);
        } else {
            excludeRoommateCalendarService.remapAll(repeatCalendar, shift);
            repeatCalendar.modify(repeatInfo.getEndDate(), repeatInfo.getRepeatType());
        }
    }

    private CalendarOccurrenceShift occurrenceShift(RepeatRoommateCalendar repeat, RepeatCalendarModifyDto.Request request) {
        boolean monthly = repeat.getRepeatType() == RepeatType.MONTHLY && request.getRepeatInfo() != null
                && request.getRepeatInfo().getRepeatType() == RepeatType.MONTHLY;
        return new CalendarOccurrenceShift(request.getOriginalCalendar().getStartDate(),
                request.getCalendar().getStartDate(), monthly);
    }

    private CalendarInfoDto applyOriginalOccurrenceDelta(RoommateCalendar calendar,
            RepeatCalendarModifyDto.Request request, CalendarOccurrenceShift shift, RepeatType originalType) {
        CalendarInfoDto calendarDto = request.getCalendar();
        LocalDateTime start = shift.firstStart(calendar.getStartDate());
        RepeatType updatedType = request.getRepeatInfo().getRepeatType();
        if (originalType != updatedType) {
            // Keep the requested occurrence on the new cadence without extending the series backwards.
            LocalDateTime selectedStart = calendarDto.getStartDate();
            long days = ChronoUnit.DAYS.between(start.toLocalDate(), selectedStart.toLocalDate());
            start = switch (updatedType) {
                case WEEKLY -> selectedStart.minusWeeks(days / 7);
                case BI_WEEKLY -> selectedStart.minusWeeks((days / 14) * 2);
                case MONTHLY -> firstMonthlyOccurrence(selectedStart, start.toLocalDate());
            };
        }
        Duration duration = Duration.between(calendarDto.getStartDate(), calendarDto.getEndDate());
        return CalendarInfoDto.builder()
                .myRoommateId(calendarDto.getMyRoommateId())
                .title(calendarDto.getTitle())
                .contents(calendarDto.getContents())
                .startDate(start)
                .endDate(start.plus(duration))
                .isAllDay(calendarDto.getIsAllDay())
                .build();
    }

    private void validateEdit(CalendarInfoDto calendar, RepeatCalendarInfo repeatInfo) {
        if (calendar == null || calendar.getStartDate() == null || calendar.getEndDate() == null
                || calendar.getEndDate().isBefore(calendar.getStartDate())
                || (repeatInfo != null && (repeatInfo.getRepeatType() == null
                || (repeatInfo.getEndDate() != null && repeatInfo.getEndDate().isBefore(calendar.getStartDate()))))) {
            throw new BusinessException(CommonErrorCode.BAD_REQUEST);
        }
    }

    private void validateOriginalOccurrence(
            RoommateCalendar calendar, RepeatRoommateCalendar repeatCalendar, OriginalCalendar originalCalendar
    ) {
        if (originalCalendar == null || originalCalendar.getStartDate() == null || originalCalendar.getEndDate() == null
                || originalCalendar.getEndDate().isBefore(originalCalendar.getStartDate())) {
            throw new BusinessException(CommonErrorCode.BAD_REQUEST);
        }

        LocalDateTime occurrenceStart = originalCalendar.getStartDate();
        LocalDateTime occurrenceEnd = originalCalendar.getEndDate();
        LocalDateTime expectedStart = firstOccurrenceOnOrAfter(
                calendar.getStartDate(), occurrenceStart.toLocalDate(), repeatCalendar.getRepeatType());
        Duration masterDuration = Duration.between(calendar.getStartDate(), calendar.getEndDate());

        if (!expectedStart.equals(occurrenceStart)
                || !occurrenceEnd.equals(occurrenceStart.plus(masterDuration))
                || !isWithinRepeatEnd(occurrenceStart, repeatCalendar.getEndDate())
                || excludeRoommateCalendarService.exists(repeatCalendar, occurrenceStart)) {
            throw new BusinessException(CommonErrorCode.BAD_REQUEST);
        }
    }

    private LocalDateTime previousOccurrenceEndDate(OriginalCalendar originalCalendar, RepeatType repeatType) {
        Duration duration = Duration.between(originalCalendar.getStartDate(), originalCalendar.getEndDate());
        LocalDateTime previousStartDate = switch (repeatType) {
            case WEEKLY -> originalCalendar.getStartDate().minusWeeks(1);
            case BI_WEEKLY -> originalCalendar.getStartDate().minusWeeks(2);
            case MONTHLY -> originalCalendar.getStartDate().minusMonths(1);
        };
        LocalDateTime previousEnd = previousStartDate.plus(duration);
        // Use a full second to stay distinct after databases with microsecond precision persist the cutoff.
        LocalDateTime cutoff = originalCalendar.getStartDate().minusSeconds(1);
        return previousEnd.isBefore(cutoff) ? previousEnd : cutoff;
    }

    @Transactional
    public CalendarDto.Response delete(Long memberId, Long calendarId) {
        RoommateCalendar calendar = roommateCalendarService.findByIdForUpdateOrThrow(calendarId);

        if (!calendar.isOwner(memberId)) {
            throw new BusinessException(MyRoommateErrorCode.CALENDER_ACCESS_DENIED);
        }

        calendar.softDelete();
        return CalendarDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }
}
