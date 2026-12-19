package org.example.knockin.mate.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import org.springframework.web.context.WebApplicationContext;
import org.example.knockin.verification.entity.LoginProviderType;
import org.example.knockin.member.entity.MemberRole;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.mate.dto.CalendarDto;
import org.example.knockin.mate.dto.RepeatCalendarDto.RepeatCalendarInfo;
import org.example.knockin.mate.dto.RepeatCalendarModifyDto;
import org.example.knockin.mate.dto.RepeatCalendarModifyType;
import org.example.knockin.mate.entity.*;
import org.example.knockin.mate.repository.RepeatRoommateCalendarRepository;
import org.example.knockin.mate.repository.RoommateCalendarRepository;
import org.example.knockin.support.IsolatedExternalServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@IsolatedExternalServices
@SpringBootTest(properties = "seed.load-test.records-per-entity=0")
@ActiveProfiles("test")
@Transactional
class CalendarEditIntegrationTest {
    private static final long OWNER = 930001L;
    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 1, 10, 0);
    @Autowired private WebApplicationContext context;
    @Autowired private EntityManager em;
    @Autowired private CalendarServiceImpl service;
    @Autowired private RoommateCalendarRepository calendars;
    @Autowired private RepeatRoommateCalendarRepository repeats;
    @Autowired private org.springframework.transaction.support.TransactionTemplate transactions;
    private MyRoommate group;
    private RoommateCalendarCategory category;

    @BeforeEach
    void setUp() {
        RoommateMatchingRequired required = RoommateMatchingRequired.builder()
                .requesterId(OWNER).requesteeId(930002L).chattingRoomId(930003L)
                .status(RoommateRequiredStatus.ACCEPTED).build();
        em.persist(required);
        group = MyRoommate.builder().roommateMatchingRequired(required).build();
        em.persist(group);
        category = RoommateCalendarCategory.builder().name("청소").build();
        em.persist(category);
        RoommateCalendarColor color = RoommateCalendarColor.builder().color("#123456").build();
        em.persist(color);
        em.persist(RoommateCalendarCategoryColor.builder().myRoommate(group)
                .roommateCalendarCategory(category).roommateCalendarColor(color).build());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void normalEditPersistsAndReadsExplicitAllDayFlag(boolean allDay) {
        RoommateCalendar calendar = calendar(!allDay);
        CalendarDto.Request request = normalRequest(allDay);
        // Different timestamps prove that reads use the stored flag, not timestamp equality.
        service.modifyCalendar(OWNER, calendar.getId(), request);
        flush();
        assertAllDay(calendar.getId(), allDay, START);
    }

    @Test
    void omittedFlagPreservesExistingAllDaySetting() {
        RoommateCalendar calendar = calendar(true);
        CalendarDto.Request request = normalRequest(null);
        service.modifyCalendar(OWNER, calendar.getId(), request);
        flush();
        assertAllDay(calendar.getId(), true, START);
    }

    @ParameterizedTest
    @EnumSource(value = RepeatCalendarModifyType.class, names = {"THIS", "THIS_AND_FOLLOWING"})
    void splitOccurrenceInheritsAllDayFlagWhenOmitted(RepeatCalendarModifyType type) {
        RoommateCalendar master = calendar(true);
        repeat(master);

        service.modifyRepeat(OWNER, master.getId(), group, repeatRequest(type, null));
        flush();

        assertAllDay(edited().getId(), true, START.plusWeeks(1));
    }

    static Stream<Arguments> repeatEdits() {
        return Stream.of(RepeatCalendarModifyType.values())
                .flatMap(type -> Stream.of(Arguments.of(type, true), Arguments.of(type, false)));
    }

    @ParameterizedTest
    @MethodSource("repeatEdits")
    void everyRepeatEditScopePersistsAllDayAndPreservesUnaffectedOccurrences(
            RepeatCalendarModifyType type, boolean allDay) {
        RoommateCalendar master = calendar(!allDay);
        repeat(master);
        RepeatCalendarModifyDto.Request request = repeatRequest(type, allDay);
        service.modifyRepeat(OWNER, master.getId(), group, request);
        flush();
        RoommateCalendar edited = edited();
        LocalDateTime expectedStart = START.plusWeeks(1);
        assertAllDay(edited.getId(), allDay, expectedStart);
        if (type != RepeatCalendarModifyType.ALL) {
            assertThat(calendars.findById(master.getId()).orElseThrow().getIsAllDay()).isEqualTo(!allDay);
        }
        if (type == RepeatCalendarModifyType.THIS) {
            assertThat(repeats.findOneByRoommateCalendar(edited)).isEmpty();
            assertThat(daily(8)).hasSize(1); // Original occurrence is excluded.
        } else {
            assertThat(repeats.findOneByRoommateCalendar(edited)).get().satisfies(repeat -> {
                assertThat(repeat.getRepeatType()).isEqualTo(RepeatType.BI_WEEKLY);
                assertThat(repeat.getEndDate()).isNull();
            });
        }
    }

    @Test
    void allScopeTimeShiftMovesExcludedOccurrenceWithTheSeries() {
        RoommateCalendar master = calendar(false);
        RepeatRoommateCalendar repeat = repeat(master);
        LocalDateTime selectedOccurrence = START.plusWeeks(1);
        LocalDateTime excludedOccurrence = START.plusWeeks(2);
        em.persist(ExcludeRoommateCalendar.builder().repeatRoommateCalendar(repeat)
                .excludeAt(excludedOccurrence).build());

        RepeatCalendarModifyDto.Request request = repeatRequest(RepeatCalendarModifyType.ALL, false);
        request.getRepeatInfo().setRepeatType(RepeatType.WEEKLY);
        request.getCalendar().setStartDate(selectedOccurrence.plusHours(1));
        request.getCalendar().setEndDate(selectedOccurrence.plusHours(2));

        service.modifyRepeat(OWNER, master.getId(), group, request);
        flush();

        List<ExcludeRoommateCalendar> exclusions = em.createQuery(
                        "select e from ExcludeRoommateCalendar e where e.repeatRoommateCalendar.id = :id",
                        ExcludeRoommateCalendar.class)
                .setParameter("id", repeat.getId())
                .getResultList();
        assertThat(exclusions).extracting(ExcludeRoommateCalendar::getExcludeAt)
                .containsExactly(excludedOccurrence.plusHours(1));
        assertThat(daily(8)).hasSize(1);
        assertThat(daily(15)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void splitSeriesPreservesFutureExclusions(int shiftedHours) {
        RoommateCalendar master = calendar(false);
        repeat(master);
        // First detach December 15, then edit December 8 and following.
        var single = repeatRequest(RepeatCalendarModifyType.THIS, false);
        single.getOriginalCalendar().setStartDate(START.plusWeeks(2));
        single.getOriginalCalendar().setEndDate(START.plusWeeks(2).plusHours(1));
        single.getCalendar().setStartDate(START.plusWeeks(2));
        single.getCalendar().setEndDate(START.plusWeeks(2).plusHours(1));
        service.modifyRepeat(OWNER, master.getId(), group, single);
        var split = repeatRequest(RepeatCalendarModifyType.THIS_AND_FOLLOWING, true);
        split.getRepeatInfo().setRepeatType(RepeatType.WEEKLY);
        split.getCalendar().setStartDate(START.plusWeeks(1).plusHours(shiftedHours));
        split.getCalendar().setEndDate(START.plusWeeks(1).plusHours(shiftedHours + 1));
        service.modifyRepeat(OWNER, master.getId(), group, split);
        flush();
        assertThat(daily(15)).hasSize(1);
        assertThat(daily(8)).hasSize(1);
        assertThat(daily(22)).hasSize(1);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void deletedCalendarCannotBeEdited(boolean recurring) {
        RoommateCalendar master = calendar(false);
        if (recurring) repeat(master);
        master.softDelete();
        flush();
        assertThatThrownBy(() -> {
            if (recurring) {
                service.modifyRepeat(OWNER, master.getId(), group,
                        repeatRequest(RepeatCalendarModifyType.THIS, false));
            } else {
                service.modifyCalendar(OWNER, master.getId(), normalRequest(true));
            }
        }).isInstanceOf(BusinessException.class);
    }

    @ParameterizedTest
    @EnumSource(RepeatType.class)
    void splitSeriesCanBeEditedAgainAsSingleOccurrence(RepeatType type) {
        RoommateCalendar master = calendar(false);
        repeat(master);
        var split = repeatRequest(RepeatCalendarModifyType.THIS_AND_FOLLOWING, true);
        split.getRepeatInfo().setRepeatType(type);
        service.modifyRepeat(OWNER, master.getId(), group, split);
        flush();
        Long newId = edited().getId();
        var single = repeatRequest(RepeatCalendarModifyType.THIS, false);
        service.modifyRepeat(OWNER, newId, group, single);
        flush();
        assertThat(daily(1)).hasSize(1);
        assertThat(daily(8)).hasSize(1);
        LocalDateTime next = switch (type) {
            case WEEKLY -> START.plusWeeks(2);
            case BI_WEEKLY -> START.plusWeeks(3);
            case MONTHLY -> START.plusWeeks(1).plusMonths(1);
        };
        assertThat(service.findDailyList(group, next.getYear(), next.getMonthValue(), next.getDayOfMonth())
                .getCalendars()).hasSize(1);
    }

    static Stream<Arguments> monthlyMoves() {
        return Stream.of(RepeatCalendarModifyType.ALL, RepeatCalendarModifyType.THIS_AND_FOLLOWING)
                .flatMap(scope -> Stream.of(Arguments.of(scope, 1), Arguments.of(scope, 31)));
    }

    @ParameterizedTest
    @MethodSource("monthlyMoves")
    void monthlyDateMoveAcrossFebruaryPreservesRequestedDayAndExclusions(RepeatCalendarModifyType scope, int day) {
        RoommateCalendar master = calendar(false);
        var initial = normalRequest(false).getCalendar();
        initial.setStartDate(LocalDateTime.of(2027, 1, 28, 10, 0));
        initial.setEndDate(initial.getStartDate().plusHours(1));
        master.modify(initial);
        RepeatRoommateCalendar rule = repeat(master);
        rule.modify(null, RepeatType.MONTHLY);
        em.persist(ExcludeRoommateCalendar.builder().repeatRoommateCalendar(rule)
                .excludeAt(LocalDateTime.of(2027, 3, 28, 10, 0)).build());
        var request = repeatRequest(scope, false);
        request.getOriginalCalendar().setStartDate(LocalDateTime.of(2027, 2, 28, 10, 0));
        request.getOriginalCalendar().setEndDate(LocalDateTime.of(2027, 2, 28, 11, 0));
        request.getCalendar().setStartDate(LocalDateTime.of(2027, 3, day, 10, 0));
        request.getCalendar().setEndDate(LocalDateTime.of(2027, 3, day, 11, 0));
        request.getRepeatInfo().setRepeatType(RepeatType.MONTHLY);
        service.modifyRepeat(OWNER, master.getId(), group, request);
        flush();
        assertThat(service.findDailyList(group, 2027, 3, day).getCalendars()).hasSize(1);
        assertThat(service.findDailyList(group, 2027, 4, 1).getCalendars()).isEmpty();
        assertThat(service.findDailyList(group, 2027, 5, day).getCalendars()).hasSize(1);
    }

    @Test
    void concurrentSingleOccurrenceEditsCreateOnlyOneDetachedCalendar() throws Exception {
        RoommateCalendar master = calendar(false);
        repeat(master);
        Long masterId = master.getId();
        Long groupId = group.getId();
        Long requiredId = group.getRoommateMatchingRequired().getId();
        Long categoryId = category.getId();
        Long colorId = em.createQuery("select c.roommateCalendarColor.id from RoommateCalendarCategoryColor c "
                        + "where c.myRoommate.id = :id", Long.class)
                .setParameter("id", groupId).getSingleResult();
        org.springframework.test.context.transaction.TestTransaction.flagForCommit();
        org.springframework.test.context.transaction.TestTransaction.end();
        var ready = new java.util.concurrent.CountDownLatch(4);
        var start = new java.util.concurrent.CountDownLatch(1);
        var executor = java.util.concurrent.Executors.newFixedThreadPool(4);
        try {
            var results = new java.util.ArrayList<java.util.concurrent.Future<Boolean>>();
            for (int i = 0; i < 4; i++) {
                results.add(executor.submit(() -> {
                    var request = repeatRequest(RepeatCalendarModifyType.THIS, false);
                    ready.countDown();
                    if (!start.await(10, java.util.concurrent.TimeUnit.SECONDS)) {
                        throw new AssertionError("Concurrent edits did not start");
                    }
                    try {
                        service.modifyRepeat(OWNER, masterId, group, request);
                        return true;
                    } catch (BusinessException rejected) {
                        assertThat(rejected.getErrorCode())
                                .isEqualTo(org.example.knockin.global.exception.CommonErrorCode.BAD_REQUEST);
                        return false;
                    }
                }));
            }
            assertThat(ready.await(10, java.util.concurrent.TimeUnit.SECONDS)).isTrue();
            start.countDown();
            int successes = 0;
            for (var result : results) {
                if (result.get(20, java.util.concurrent.TimeUnit.SECONDS)) successes++;
            }
            assertThat(successes).isEqualTo(1);
            transactions.executeWithoutResult(status -> {
                assertThat(em.createQuery("select count(c) from RoommateCalendar c where c.myRoommate.id = :id", Long.class)
                        .setParameter("id", groupId).getSingleResult()).isEqualTo(2L);
                assertThat(em.createQuery("select count(e) from ExcludeRoommateCalendar e "
                                + "where e.repeatRoommateCalendar.roommateCalendar.id = :id", Long.class)
                        .setParameter("id", masterId).getSingleResult()).isEqualTo(1L);
            });
        } finally {
            start.countDown();
            executor.shutdownNow();
            executor.awaitTermination(20, java.util.concurrent.TimeUnit.SECONDS);
            transactions.executeWithoutResult(status -> {
                // These fixture rows were committed so the worker transactions could see them.
                em.createQuery("delete from RoommateCalendarCategoryColor c where c.myRoommate.id = :id")
                        .setParameter("id", groupId).executeUpdate();
                em.remove(em.find(MyRoommate.class, groupId));
                em.flush();
                em.remove(em.find(RoommateMatchingRequired.class, requiredId));
                em.remove(em.find(RoommateCalendarCategory.class, categoryId));
                em.remove(em.find(RoommateCalendarColor.class, colorId));
            });
        }
    }

    @ParameterizedTest
    @EnumSource(RepeatType.class)
    void normalCalendarCanBecomeAnyRepeatType(RepeatType type) {
        RoommateCalendar calendar = calendar(false);
        CalendarDto.Request request = normalRequest(true);
        request.setRepeatInfo(RepeatCalendarInfo.builder().repeatType(type).build());
        service.modifyCalendar(OWNER, calendar.getId(), request);
        flush();
        RoommateCalendar stored = calendars.findById(calendar.getId()).orElseThrow();
        assertThat(repeats.findOneByRoommateCalendar(stored)).get()
                .extracting(RepeatRoommateCalendar::getRepeatType).isEqualTo(type);
        assertAllDay(calendar.getId(), true, START);
        LocalDateTime next = switch (type) {
            case WEEKLY -> START.plusWeeks(1);
            case BI_WEEKLY -> START.plusWeeks(2);
            case MONTHLY -> START.plusMonths(1);
        };
        assertThat(service.findDailyList(group, next.getYear(), next.getMonthValue(), next.getDayOfMonth())
                .getCalendars()).hasSize(1);
    }

    @ParameterizedTest
    @EnumSource(RepeatCalendarModifyType.class)
    void repeatCanBeDisabledForEveryScope(RepeatCalendarModifyType type) {
        RoommateCalendar master = calendar(false);
        RepeatRoommateCalendar repeat = repeat(master);
        em.persist(ExcludeRoommateCalendar.builder().repeatRoommateCalendar(repeat)
                .excludeAt(START.plusWeeks(3)).build());
        RepeatCalendarModifyDto.Request request = repeatRequest(type, true);
        request.setRepeatInfo(null);
        service.modifyRepeat(OWNER, master.getId(), group, request);
        flush();
        RoommateCalendar edited = edited();
        assertThat(repeats.findOneByRoommateCalendar(edited)).isEmpty();
        assertAllDay(edited.getId(), true, START.plusWeeks(1));
        assertThat(daily(8)).hasSize(1);
        assertThat(daily(15)).hasSize(type == RepeatCalendarModifyType.THIS ? 1 : 0);
        assertThat(daily(1)).hasSize(type == RepeatCalendarModifyType.ALL ? 0 : 1);
        if (type == RepeatCalendarModifyType.ALL) {
            assertThat(em.createQuery("select e from ExcludeRoommateCalendar e where e.repeatRoommateCalendar.id = :id")
                    .setParameter("id", repeat.getId()).getResultList()).isEmpty();
        }
    }

    @Test
    void allDaySpanningMultipleDatesIncludesItsFinalDateInDailyAndMonthlyReads() {
        RoommateCalendar calendar = calendar(false);
        CalendarDto.Request request = normalRequest(true);
        request.getCalendar().setEndDate(START.plusDays(2).toLocalDate().atStartOfDay());
        service.modifyCalendar(OWNER, calendar.getId(), request);
        flush();
        assertThat(daily(3)).hasSize(1);
        assertThat(daily(4)).isEmpty();
        assertThat(service.findCalendarDays(group.getId(), START.toLocalDate(), START.toLocalDate().plusDays(4)))
                .extracting(day -> day.getExists()).containsExactly(true, true, true, false);
    }

    @Test
    void existingSeriesCannotBeChangedThroughNormalEndpoint() {
        RoommateCalendar master = calendar(false);
        repeat(master);
        assertThatThrownBy(() -> service.modifyCalendar(OWNER, master.getId(), normalRequest(true)))
                .isInstanceOf(BusinessException.class);
        assertThat(master.getTitle()).isEqualTo("기존");
    }

    @Test
    void invalidDatesAndUnauthorizedChangesAreRejected() {
        RoommateCalendar calendar = calendar(false);
        CalendarDto.Request request = normalRequest(true);
        request.getCalendar().setEndDate(START.minusDays(1));
        assertThatThrownBy(() -> service.modifyCalendar(OWNER, calendar.getId(), request))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.modifyCalendar(930002L, calendar.getId(), normalRequest(true)))
                .isInstanceOf(BusinessException.class);
        assertThat(calendar.getIsAllDay()).isFalse();
    }

    @Test
    void httpEndpointsAcceptRepeatConversionAndNullRepeatInfoForCancellation() throws Exception {
        RoommateCalendar calendar = calendar(false);
        var principal = new PrincipalDetails(new MemberPrincipalDto(OWNER, "calendar-edit",
                LoginProviderType.KAKAO,
                MemberRole.USER));
        var security = SecurityContextHolder.getContext();
        security.setAuthentication(UsernamePasswordAuthenticationToken
                .authenticated(principal, null, principal.getAuthorities()));
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String payload = """
                {"calendar":{"myRoommateId":%d,"title":"수정","contents":"수정 내용",
                "startDate":"2026-12-01T10:00:00","endDate":"2026-12-01T11:00:00","isAllDay":true},
                "categoryId":%d,"memberIds":[%d],"repeatInfo":{"repeatType":"WEEKLY","endDate":null}}
                """.formatted(group.getId(), category.getId(), OWNER);
        try {
            mvc.perform(put("/roommates/me/calendar/{id}", calendar.getId())
                            .contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isOk());
            flush();
            assertThat(repeats.findOneByRoommateCalendar(calendars.findById(calendar.getId()).orElseThrow()))
                    .isPresent();
            String cancellation = payload.replace("{\"repeatType\":\"WEEKLY\",\"endDate\":null}", "null")
                    .stripTrailing();
            cancellation = cancellation.substring(0, cancellation.length() - 1) + """
                    ,"modifyType":"ALL","originalCalendar":{
                    "startDate":"2026-12-01T10:00:00","endDate":"2026-12-01T11:00:00"}}
                    """;
            mvc.perform(put("/roommates/me/calendar/repeat/{id}", calendar.getId())
                            .contentType(MediaType.APPLICATION_JSON).content(cancellation))
                    .andExpect(status().isOk());
            flush();
            assertThat(repeats.findOneByRoommateCalendar(calendars.findById(calendar.getId()).orElseThrow()))
                    .isEmpty();
            assertAllDay(calendar.getId(), true, START);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @ParameterizedTest
    @EnumSource(value = RepeatType.class, names = {"BI_WEEKLY", "MONTHLY"})
    void allCadenceChangeKeepsRequestedOccurrence(RepeatType newType) {
        RoommateCalendar master = calendar(false);
        repeat(master);
        var request = repeatRequest(RepeatCalendarModifyType.ALL, false);
        request.getRepeatInfo().setRepeatType(newType);
        service.modifyRepeat(OWNER, master.getId(), group, request);
        flush();
        assertThat(daily(8)).hasSize(1);
        assertThat(daily(1)).isEmpty();
        assertThat(calendars.findById(master.getId()).orElseThrow().getStartDate()).isEqualTo(START.plusWeeks(1));
    }

    static Stream<Arguments> cadenceChanges() {
        return Stream.of(RepeatType.values()).flatMap(oldType -> Stream.of(RepeatType.values())
                .filter(newType -> newType != oldType).map(newType -> Arguments.of(oldType, newType)));
    }

    @ParameterizedTest
    @MethodSource("cadenceChanges")
    void allCadenceChangesPreserveSelectedDateAndAllowSubsequentSingleEdit(RepeatType oldType, RepeatType newType) {
        RoommateCalendar master = calendar(false);
        repeat(master).modify(null, oldType);
        LocalDateTime selected = switch (oldType) {
            case WEEKLY -> START.plusWeeks(3);
            case BI_WEEKLY -> START.plusWeeks(6);
            case MONTHLY -> START.plusMonths(3);
        };
        var request = repeatRequest(RepeatCalendarModifyType.ALL, false);
        request.getOriginalCalendar().setStartDate(selected);
        request.getOriginalCalendar().setEndDate(selected.plusHours(1));
        LocalDateTime updated = selected.plusDays(2).plusHours(2);
        request.getCalendar().setStartDate(updated);
        request.getCalendar().setEndDate(updated.plusHours(3));
        request.getRepeatInfo().setRepeatType(newType);
        request.getRepeatInfo().setEndDate(updated.plusHours(3));
        service.modifyRepeat(OWNER, master.getId(), group, request);
        flush();
        var stored = calendars.findById(master.getId()).orElseThrow();
        assertThat(stored.getStartDate()).isBetween(START.plusDays(2).plusHours(2), updated);
        assertThat(service.findDailyList(group, updated.getYear(), updated.getMonthValue(), updated.getDayOfMonth())
                .getCalendars()).hasSize(1);
        // The selected occurrence must also remain a valid target for a subsequent THIS edit.
        request.setModifyType(RepeatCalendarModifyType.THIS);
        request.getOriginalCalendar().setStartDate(updated);
        request.getOriginalCalendar().setEndDate(updated.plusHours(3));
        service.modifyRepeat(OWNER, master.getId(), group, request);
        flush();
        assertThat(service.findDailyList(group, updated.getYear(), updated.getMonthValue(), updated.getDayOfMonth())
                .getCalendars()).hasSize(1);
    }

    private RoommateCalendar calendar(boolean allDay) {
        RoommateCalendar calendar = RoommateCalendar.builder().myRoommate(group).memberId(OWNER)
                .roommateCalendarCategory(category).title("기존").contents("내용")
                .startDate(START).endDate(START.plusHours(1)).isAllDay(allDay).build();
        em.persist(calendar);
        return calendar;
    }

    private RepeatRoommateCalendar repeat(RoommateCalendar calendar) {
        RepeatRoommateCalendar repeat = RepeatRoommateCalendar.builder().roommateCalendar(calendar)
                .repeatType(RepeatType.WEEKLY).endDate(START.plusMonths(2)).build();
        em.persist(repeat);
        return repeat;
    }

    private CalendarDto.Request normalRequest(Boolean allDay) {
        CalendarDto.Request request = new CalendarDto.Request();
        request.setCalendar(CalendarDto.CalendarInfoDto.builder().myRoommateId(group.getId())
                .title("수정").contents("수정 내용").startDate(START).endDate(START.plusHours(1))
                .isAllDay(allDay).build());
        request.setCategoryId(category.getId());
        request.setMemberIds(List.of(OWNER));
        return request;
    }

    private RepeatCalendarModifyDto.Request repeatRequest(RepeatCalendarModifyType type, Boolean allDay) {
        RepeatCalendarModifyDto.Request request = new RepeatCalendarModifyDto.Request();
        CalendarDto.Request basic = normalRequest(allDay);
        basic.getCalendar().setStartDate(START.plusWeeks(1));
        basic.getCalendar().setEndDate(START.plusWeeks(1).plusHours(1));
        request.setCalendar(basic.getCalendar());
        request.setCategoryId(category.getId());
        request.setMemberIds(List.of(OWNER));
        request.setModifyType(type);
        request.setRepeatInfo(RepeatCalendarInfo.builder().repeatType(RepeatType.BI_WEEKLY).build());
        RepeatCalendarModifyDto.OriginalCalendar original = new RepeatCalendarModifyDto.OriginalCalendar();
        original.setStartDate(START.plusWeeks(1));
        original.setEndDate(START.plusWeeks(1).plusHours(1));
        request.setOriginalCalendar(original);
        return request;
    }

    private void flush() {
        em.flush();
        em.clear();
    }

    private RoommateCalendar edited() {
        return calendars.findAll().stream().filter(c -> c.getMyRoommate().getId().equals(group.getId()))
                .filter(c -> c.getTitle().equals("수정")).findFirst().orElseThrow();
    }

    private List<?> daily(int day) {
        return service.findDailyList(group, 2026, 12, day).getCalendars();
    }

    private void assertAllDay(Long id, boolean allDay, LocalDateTime date) {
        assertThat(calendars.findById(id).orElseThrow().getIsAllDay()).isEqualTo(allDay);
        assertThat(service.findCalendarDetail(OWNER, group.getId(), id, null)
                .getCalendarBasicInfo().getIsAllDay()).isEqualTo(allDay);
        assertThat(service.findDailyList(group, date.getYear(), date.getMonthValue(), date.getDayOfMonth())
                .getCalendars()).anySatisfy(item -> {
                    assertThat(item.getCalendarBasicInfo().getCalendarId()).isEqualTo(id);
                    assertThat(item.getCalendarBasicInfo().getIsAllDay()).isEqualTo(allDay);
                });
    }
}
