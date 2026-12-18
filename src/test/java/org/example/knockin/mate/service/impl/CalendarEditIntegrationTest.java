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
        LocalDateTime expectedStart = type == RepeatCalendarModifyType.ALL ? START : START.plusWeeks(1);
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
