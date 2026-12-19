package org.example.knockin.mate.service.impl;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RepeatRoommateCalendar;
import org.example.knockin.mate.entity.RepeatType;
import org.example.knockin.mate.entity.RoommateCalendar;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.example.knockin.mate.entity.RoommateCalendarCategoryColor;
import org.example.knockin.mate.entity.RoommateCalendarColor;
import org.example.knockin.mate.entity.RoommateCalendarMember;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.entity.RoommateRequiredStatus;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.support.IsolatedExternalServices;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@IsolatedExternalServices
@SpringBootTest(properties = "seed.load-test.records-per-entity=0")
@ActiveProfiles("test")
@Transactional
class RoommateUpcomingCalendarIntegrationTest {
    private static final String URL = "/roommates/me/calendar/upcoming";
    @Autowired private EntityManager entityManager;
    @Autowired private WebApplicationContext context;
    private MockMvc mvc;
    private MyRoommate roommates;
    private Long memberId;
    private Long partnerId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        memberId = persistMember("upcoming-owner", "종민");
        partnerId = persistMember("upcoming-partner", "수현");
        RoommateMatchingRequired required = RoommateMatchingRequired.builder()
                .requesterId(memberId).requesteeId(partnerId).chattingRoomId(910003L)
                .status(RoommateRequiredStatus.ACCEPTED).build();
        entityManager.persist(required);
        roommates = MyRoommate.builder().roommateMatchingRequired(required).build();
        entityManager.persist(roommates);
        PrincipalDetails principal = new PrincipalDetails(
                new MemberPrincipalDto(memberId, "upcoming-owner", LoginProviderType.KAKAO, MemberRole.USER));
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities()));
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void homeReturnsRoommateCardAndUpcomingCalendar() throws Exception {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        LocalDate nextSaturday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY)).plusWeeks(1);
        RoommateCalendarCategory category = RoommateCalendarCategory.builder().name("생활").build();
        entityManager.persist(category);
        schedule(category, "지난 일정", today.minusDays(1));
        RoommateCalendar upcoming = schedule(category, "장보기", today.plusDays(1));
        schedule(category, "다음 주 마지막 일정", nextSaturday);
        schedule(category, "다다음 주 일정", nextSaturday.plusDays(1));
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(roommates.getId()))
                .andExpect(jsonPath("$.data.myRoommateInfo.memberId").value(partnerId))
                .andExpect(jsonPath("$.data.myRoommateInfo.memberName").value("수현"))
                .andExpect(jsonPath("$.data.chatRoomId").value(910003L))
                .andExpect(jsonPath("$.data.score").isNumber())
                .andExpect(jsonPath("$.data.upComings.length()").value(2))
                .andExpect(jsonPath("$.data.upComings[0].calendarId").value(upcoming.getId()))
                .andExpect(jsonPath("$.data.upComings[0].title").value("장보기"))
                .andExpect(jsonPath("$.data.upComings[1].targetDate").value(nextSaturday.toString()));
    }

    @Test
    void homeShowsAllCalendarColorsForTwoWeeksBeyondThreeUpcomingItems() throws Exception {
        LocalDate start = LocalDate.now(ZoneId.of("Asia/Seoul")).with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate lastDay = start.plusDays(13);
        RoommateCalendarCategory basic = RoommateCalendarCategory.builder().name("기타").build();
        entityManager.persist(basic);
        RoommateCalendarCategory cleaning = categoryWithColor("청소", "#0000FF");
        RoommateCalendarCategory shopping = categoryWithColor("장보기", "#FF0000");
        schedule(basic, "이번 주 일요일", start);
        schedule(cleaning, "거실", start.plusWeeks(1));
        schedule(cleaning, "주방", start.plusWeeks(1));
        schedule(cleaning, "욕실", start.plusWeeks(1));
        schedule(cleaning, "분리수거", lastDay);
        schedule(cleaning, "빨래", lastDay);
        schedule(shopping, "생필품", lastDay);
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.upComings.length()").value(3))
                .andExpect(jsonPath("$.data.calendarDays.length()").value(14))
                .andExpect(jsonPath("$.data.calendarDays[0].targetDate").value(start.toString()))
                .andExpect(jsonPath("$.data.calendarDays[0].exists").value(true))
                .andExpect(jsonPath("$.data.calendarDays[0].colors").isEmpty())
                .andExpect(jsonPath("$.data.calendarDays[1].exists").value(false))
                .andExpect(jsonPath("$.data.calendarDays[1].colors").isEmpty())
                .andExpect(jsonPath("$.data.calendarDays[13].targetDate").value(lastDay.toString()))
                .andExpect(jsonPath("$.data.calendarDays[13].exists").value(true))
                .andExpect(jsonPath("$.data.calendarDays[13].colors.length()").value(2))
                .andExpect(jsonPath("$.data.calendarDays[13].colors[0]").value("#0000FF"))
                .andExpect(jsonPath("$.data.calendarDays[13].colors[1]").value("#FF0000"));
    }

    @Test
    void homeReturnsNotFoundWithoutActiveRoommates() throws Exception {
        roommates.softDelete();
        entityManager.flush();

        mvc.perform(get("/home")).andExpect(status().isNotFound());
    }

    @Test
    void returnsThreeUpcomingOccurrencesByDefaultAndAcceptsSmallerCount() throws Exception {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        RoommateCalendarCategory category = categoryWithColor("생활", "#0000FF");
        RoommateCalendar weekly = schedule(category, "청소", today.minusWeeks(1));
        entityManager.persist(RepeatRoommateCalendar.builder().roommateCalendar(weekly)
                .repeatType(RepeatType.WEEKLY).build());
        schedule(category, "어제 일정", today.minusDays(1));
        RoommateCalendar shared = schedule(category, "장보기", today.plusDays(1));
        entityManager.persist(RoommateCalendarMember.of(shared, partnerId));
        schedule(category, "네 번째 일정", today.plusDays(8));
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get(URL).param("startDate", today.minusDays(3).toString())
                        .param("endDate", today.plusDays(10).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.calendars.length()").value(3))
                .andExpect(jsonPath("$.data.calendars[0].calendarId").value(weekly.getId()))
                .andExpect(jsonPath("$.data.calendars[0].targetDate").value(today.toString()))
                .andExpect(jsonPath("$.data.calendars[0].title").value("청소"))
                .andExpect(jsonPath("$.data.calendars[0].categoryColor").value("#0000FF"))
                .andExpect(jsonPath("$.data.calendars[0].assigneeName").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.calendars[0].calendarMembers.length()").value(1))
                .andExpect(jsonPath("$.data.calendars[0].calendarMembers[0].calendarId").value(weekly.getId()))
                .andExpect(jsonPath("$.data.calendars[0].calendarMembers[0].memberId").value(memberId))
                .andExpect(jsonPath("$.data.calendars[0].calendarMembers[0].name").value("종민"))
                .andExpect(jsonPath("$.data.calendars[1].calendarMembers.length()").value(2))
                .andExpect(jsonPath("$.data.calendars[1].calendarMembers[0].name").value("종민"))
                .andExpect(jsonPath("$.data.calendars[1].calendarMembers[1].calendarId").value(shared.getId()))
                .andExpect(jsonPath("$.data.calendars[1].calendarMembers[1].memberId").value(partnerId))
                .andExpect(jsonPath("$.data.calendars[1].calendarMembers[1].name").value("수현"))
                .andExpect(jsonPath("$.data.calendars[2].targetDate").value(today.plusWeeks(1).toString()));

        mvc.perform(get(URL).param("startDate", today.plusDays(1).toString())
                        .param("endDate", today.plusDays(8).toString()).param("count", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.calendars.length()").value(1))
                .andExpect(jsonPath("$.data.calendars[0].calendarId").value(shared.getId()));
    }

    @Test
    void pastWindowIsEmptyAndStillRequiresActiveRoommates() throws Exception {
        mvc.perform(get(URL).param("startDate", "2020-01-01").param("endDate", "2020-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.calendars").isEmpty());

        roommates.softDelete();
        entityManager.flush();
        mvc.perform(get(URL).param("startDate", "2020-01-01").param("endDate", "2020-01-01"))
                .andExpect(status().isNotFound());
    }

    @Test
    void requiresBothDateParameters() throws Exception {
        mvc.perform(get(URL).param("startDate", "2028-02-29")).andExpect(status().isBadRequest());
        mvc.perform(get(URL).param("endDate", "2028-02-29")).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource({
            "2028-02-28, 2028-02-29, 0",
            "2028-02-28, 2028-02-29, 4",
            "2028-02-29, 2028-02-28, 1",
            "2028-02-28, 2028-03-13, 2",
            "2028-02-30, 2028-03-01, 3"
    })
    void rejectsInvalidCountOrDateRange(String start, String end, String count) throws Exception {
        mvc.perform(get(URL).param("startDate", start).param("endDate", end).param("count", count))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private Long persistMember(String providerId, String name) {
        Member member = Member.builder().providerType(LoginProviderType.KAKAO)
                .providerId(providerId).role(MemberRole.USER).build();
        entityManager.persist(member);
        entityManager.persist(BasicInformation.builder().member(member).name(name)
                .birth(LocalDate.of(2000, 1, 1)).gender(Gender.MALE).build());
        return member.getId();
    }

    private RoommateCalendarCategory categoryWithColor(String name, String code) {
        RoommateCalendarCategory category = RoommateCalendarCategory.builder().name(name).build();
        entityManager.persist(category);
        RoommateCalendarColor color = RoommateCalendarColor.builder().color(code).build();
        entityManager.persist(color);
        entityManager.persist(RoommateCalendarCategoryColor.builder().myRoommate(roommates)
                .roommateCalendarCategory(category).roommateCalendarColor(color).build());
        return category;
    }

    private RoommateCalendar schedule(RoommateCalendarCategory category, String title, LocalDate day) {
        RoommateCalendar calendar = RoommateCalendar.builder().myRoommate(roommates).memberId(memberId)
                .roommateCalendarCategory(category).title(title)
                .startDate(day.atStartOfDay()).endDate(day.atStartOfDay()).isAllDay(true).build();
        entityManager.persist(calendar);
        entityManager.persist(RoommateCalendarMember.of(calendar, memberId));
        return calendar;
    }
}
