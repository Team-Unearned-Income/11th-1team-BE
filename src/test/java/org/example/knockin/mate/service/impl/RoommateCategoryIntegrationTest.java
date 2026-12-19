package org.example.knockin.mate.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MyRoommateErrorCode;
import org.example.knockin.mate.dto.CalendarDto;
import org.example.knockin.mate.dto.CalendarSaveCategoryDto;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RoommateCalendar;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.example.knockin.mate.entity.RoommateCalendarCategoryColor;
import org.example.knockin.mate.entity.RoommateCalendarColor;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.entity.RoommateRequiredStatus;
import org.example.knockin.mate.repository.RoommateCalendarCategoryColorRepository;
import org.example.knockin.mate.repository.RoommateCalendarCategoryRepository;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.support.IsolatedExternalServices;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.example.knockin.mate.dto.RepeatCalendarModifyDto;
import org.example.knockin.mate.dto.RepeatCalendarModifyType;
import org.example.knockin.mate.entity.RepeatRoommateCalendar;
import org.example.knockin.mate.repository.RoommateCalendarRepository;
import org.example.knockin.mate.dto.RepeatCalendarDto;
import org.example.knockin.mate.entity.RepeatType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
class RoommateCategoryIntegrationTest {
    private static final Long REQUESTER_ID = 910001L;
    private static final Long PARTNER_ID = 910002L;
    @Autowired private EntityManager entityManager;
    @Autowired private MyRoomMateServiceImpl roommateService;
    @Autowired private CalendarServiceImpl calendarService;
    @Autowired private RoommateCalendarCategoryRepository categories;
    @Autowired private RoommateCalendarRepository calendars;
    @Autowired private RoommateCalendarCategoryColorRepository categoryColors;
    @Autowired private WebApplicationContext context;
    private MockMvc mvc;
    private MyRoommate roommates;
    private RoommateCalendarColor color;

    @BeforeEach
    void setUp() {
        RoommateMatchingRequired required = RoommateMatchingRequired.builder()
                .requesterId(REQUESTER_ID).requesteeId(PARTNER_ID).chattingRoomId(910003L)
                .status(RoommateRequiredStatus.ACCEPTED).build();
        entityManager.persist(required);
        roommates = MyRoommate.builder().roommateMatchingRequired(required).build();
        entityManager.persist(roommates);
        color = RoommateCalendarColor.builder().color("#C0FFEE").build();
        entityManager.persist(color);
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        authenticate(REQUESTER_ID);
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createsCategoryAndPersistsRoommateColorMapping() {
        RoommateCalendarCategory category = createCategory();
        entityManager.flush();
        List<RoommateCalendarCategoryColor> mappings = categoryColors.findByMyRoommateAndRoommateCalendarCategory(roommates, category);

        assertThat(mappings).singleElement().satisfies(mapping -> {
            assertThat(mapping.getRoommateCalendarColor().getId()).isEqualTo(color.getId());
            assertThat(mapping.getRoommateCalendarCategory().getName()).isEqualTo("새 카테고리");
        });
        assertThat(category.getIsDeleted()).isFalse();
    }

    @Test
    void memberWithoutRoommatesIsRejectedBeforePersistence() {
        long originalCount = categories.count();

        assertThatThrownBy(() -> roommateService.createCalendarType(request(), 919999L))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.getErrorCode()).isEqualTo(MyRoommateErrorCode.NOT_FOUND));
        assertThat(categories.count()).isEqualTo(originalCount);
    }

    @Test
    void anotherMemberCanDeleteRoommatesCategory() throws Exception {
        RoommateCalendarCategory category = createCategory();
        authenticate(919999L);

        mvc.perform(delete("/roommates/me/calendar/categories/{id}", category.getId()))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();
        assertThat(categories.findById(category.getId()).orElseThrow().getIsDeleted()).isTrue();
    }

    @Test
    void ownerCanDeleteCategoryWithoutDeletingExistingSchedule() throws Exception {
        RoommateCalendarCategory category = createCategory();
        RoommateCalendar calendar = schedule(category);

        mvc.perform(delete("/roommates/me/calendar/categories/{id}", category.getId()))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        assertThat(categories.findById(category.getId()).orElseThrow().getIsDeleted()).isTrue();
        RoommateCalendar existing = entityManager.find(RoommateCalendar.class, calendar.getId());
        assertThat(existing.getIsDeleted()).isFalse();
        assertThat(calendarService.findCalendarDetail(REQUESTER_ID, roommates.getId(), calendar.getId(), null)
                .getCalendarCategory().getName()).isEqualTo("새 카테고리");
    }

    @ParameterizedTest
    @CsvSource({"false,true", "false,false", "true,true", "true,false"})
    void savesExplicitAllDayFlagRegardlessOfTimeRange(boolean repeat, boolean allDay) throws Exception {
        RoommateCalendarCategory category = createCategory();
        String url = repeat ? "/roommates/me/calendar/repeat" : "/roommates/me/calendar";
        // 기존 시간 비교 방식과 반대되는 값을 보낸다.
        String end = allDay ? "2026-12-21T00:00:00" : "2026-12-20T00:00:00";

        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleRequest(category, repeat, end, allDay)))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        RoommateCalendar saved = entityManager.createQuery(
                        "select c from RoommateCalendar c where c.roommateCalendarCategory.id = :categoryId",
                        RoommateCalendar.class)
                .setParameter("categoryId", category.getId()).getSingleResult();
        assertThat(saved.getIsAllDay()).isEqualTo(allDay);
        assertThat(saved.getEndDate()).isEqualTo(LocalDateTime.parse(end));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void requiresAllDayFlagWhenCreatingSchedule(boolean repeat) throws Exception {
        RoommateCalendarCategory category = createCategory();
        String url = repeat ? "/roommates/me/calendar/repeat" : "/roommates/me/calendar";

        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleRequest(category, repeat, "2026-12-20T11:00:00", null)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void existingScheduleCanStillBeUpdatedWithoutAllDayFlag() throws Exception {
        RoommateCalendarCategory category = createCategory();
        RoommateCalendar calendar = schedule(category);

        mvc.perform(put("/roommates/me/calendar/{id}", calendar.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleRequest(category, false, "2026-12-20T11:00:00", null)))
                .andExpect(status().isOk());
        assertThat(calendar.getIsAllDay()).isFalse();
    }

    private String scheduleRequest(RoommateCalendarCategory category, boolean repeat, String end, Boolean allDay) {
        String options = repeat ? "\"repeatInfo\":{\"repeatType\":\"WEEKLY\"}" : "\"categoryName\":\"새 카테고리\"";
        String flag = allDay == null ? "" : ",\"isAllDay\":" + allDay;
        return """
                {
                  "calendar": {
                    "myRoommateId": %d, "title": "청소", "contents": "거실 청소",
                    "startDate": "2026-12-20T00:00:00", "endDate": "%s"%s
                  },
                  "categoryId": %d, "memberIds": [%d], %s
                }
                """.formatted(roommates.getId(), end, flag, category.getId(), REQUESTER_ID, options);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void deletedCategoryCannotBeSelectedForNewSchedule(boolean repeat) throws Exception {
        RoommateCalendarCategory category = createCategory();
        schedule(category);
        mvc.perform(delete("/roommates/me/calendar/categories/{id}", category.getId())).andExpect(status().isOk());
        CalendarDto.CalendarInfoDto info = new CalendarDto.CalendarInfoDto();
        info.setMyRoommateId(roommates.getId());
        info.setTitle("새 일정");
        info.setContents("새 일정 내용");
        info.setStartDate(LocalDateTime.of(2026, 12, 20, 10, 0));
        info.setEndDate(LocalDateTime.of(2026, 12, 20, 11, 0));
        info.setIsAllDay(false);
        CalendarDto.Request request = new CalendarDto.Request();
        request.setCategoryId(category.getId());
        request.setCalendar(info);
        request.setMemberIds(List.of(REQUESTER_ID));

        if (repeat) {
            RepeatCalendarDto.Request repeatRequest = new RepeatCalendarDto.Request();
            repeatRequest.setCategoryId(category.getId());
            repeatRequest.setCalendar(info);
            repeatRequest.setMemberIds(List.of(REQUESTER_ID));
            repeatRequest.setRepeatInfo(RepeatCalendarDto.RepeatCalendarInfo.builder()
                    .repeatType(RepeatType.WEEKLY).endDate(info.getEndDate().plusWeeks(4)).build());
            assertThatThrownBy(() -> calendarService.saveRepeat(REQUESTER_ID, roommates, repeatRequest))
                    .isInstanceOfSatisfying(BusinessException.class,
                            error -> assertThat(error.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_CATEGORY_NOT_FOUND));
        } else {
            assertThatThrownBy(() -> calendarService.saveBasic(REQUESTER_ID, roommates, request))
                    .isInstanceOfSatisfying(BusinessException.class,
                            error -> assertThat(error.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_CATEGORY_NOT_FOUND));
        }
    }

    @Test
    void calendarInfoReturnsRoommateCategoryWithColor() throws Exception {
        RoommateCalendarCategory category = createCategory();

        mvc.perform(get("/roommates/me/calendar/info/{id}", roommates.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categorys.length()").value(1))
                .andExpect(jsonPath("$.data.categorys[0].categoryId").value(category.getId()))
                .andExpect(jsonPath("$.data.categorys[0].name").value("새 카테고리"))
                .andExpect(jsonPath("$.data.categorys[0].color").value("#C0FFEE"));
    }

    @ParameterizedTest
    @EnumSource(RepeatCalendarModifyType.class)
    void repeatEditReusesSelectedCategoryAndPreservesSharedCategoryAndColor(RepeatCalendarModifyType type) {
        RoommateCalendarCategory originalCategory = createCategory();
        RoommateCalendar master = schedule(originalCategory);
        RoommateCalendar otherSchedule = schedule(originalCategory);
        persistRepeat(master);
        RoommateCalendarCategory selectedCategory = selectedCategory();
        long categoryCount = categories.count();
        long mappingCount = categoryColors.count();
        RepeatCalendarModifyDto.Request request = modifyRequest(type, selectedCategory.getId());

        calendarService.modifyRepeat(REQUESTER_ID, master.getId(), roommates, request);
        entityManager.flush();
        entityManager.clear();

        RoommateCalendar modified = calendars.findAll().stream()
                .filter(calendar -> calendar.getMyRoommate().getId().equals(roommates.getId()))
                .filter(calendar -> calendar.getTitle().equals("수정 일정"))
                .findFirst().orElseThrow();
        assertThat(modified.getRoommateCalendarCategory().getId()).isEqualTo(selectedCategory.getId());
        assertThat(calendarService.findCalendarDetail(REQUESTER_ID, roommates.getId(), modified.getId(), null)
                .getCalendarCategory().getColor()).isEqualTo("#FF0000");
        assertThat(categories.count()).isEqualTo(categoryCount);
        assertThat(categoryColors.count()).isEqualTo(mappingCount);
        assertThat(categories.findById(originalCategory.getId()).orElseThrow().getName()).isEqualTo("새 카테고리");
        assertThat(calendars.findById(otherSchedule.getId()).orElseThrow().getRoommateCalendarCategory().getId())
                .isEqualTo(originalCategory.getId());
        if (type != RepeatCalendarModifyType.ALL) {
            assertThat(calendars.findById(master.getId()).orElseThrow().getRoommateCalendarCategory().getId())
                    .isEqualTo(originalCategory.getId());
        }
    }

    @ParameterizedTest
    @EnumSource(RepeatCalendarModifyType.class)
    void repeatEditRejectsDeletedCategory(RepeatCalendarModifyType type) {
        RoommateCalendar master = schedule(createCategory());
        persistRepeat(master);
        RoommateCalendarCategory deleted = selectedCategory();
        deleted.delete();
        assertCategoryRejected(master, type, deleted.getId());
    }

    @ParameterizedTest
    @EnumSource(RepeatCalendarModifyType.class)
    void repeatEditRejectsCategoryFromAnotherRoommateGroup(RepeatCalendarModifyType type) {
        RoommateCalendar master = schedule(createCategory());
        persistRepeat(master);
        RoommateMatchingRequired required = RoommateMatchingRequired.builder()
                .requesterId(920001L).requesteeId(920002L).chattingRoomId(920003L)
                .status(RoommateRequiredStatus.ACCEPTED).build();
        entityManager.persist(required);
        MyRoommate anotherGroup = MyRoommate.builder().roommateMatchingRequired(required).build();
        entityManager.persist(anotherGroup);
        RoommateCalendarCategory otherCategory = RoommateCalendarCategory.builder().name("다른 그룹").build();
        entityManager.persist(otherCategory);
        entityManager.persist(RoommateCalendarCategoryColor.builder().myRoommate(anotherGroup)
                .roommateCalendarCategory(otherCategory).roommateCalendarColor(color).build());
        assertCategoryRejected(master, type, otherCategory.getId());
    }

    @ParameterizedTest
    @EnumSource(RepeatCalendarModifyType.class)
    void repeatEditRejectsMissingCategory(RepeatCalendarModifyType type) {
        RoommateCalendar master = schedule(createCategory());
        persistRepeat(master);
        assertCategoryRejected(master, type, Long.MAX_VALUE);
    }

    @Test
    void normalEditChangesCategoryWithoutRenamingSharedCategory() {
        RoommateCalendarCategory original = createCategory();
        RoommateCalendar calendar = schedule(original);
        RoommateCalendar other = schedule(original);
        RoommateCalendarCategory selected = selectedCategory();
        RepeatCalendarModifyDto.Request repeatRequest = modifyRequest(RepeatCalendarModifyType.ALL, selected.getId());
        CalendarDto.Request request = new CalendarDto.Request();
        request.setCalendar(repeatRequest.getCalendar());
        request.setCategoryId(selected.getId());
        request.setMemberIds(List.of(REQUESTER_ID));

        calendarService.modifyCalendar(REQUESTER_ID, calendar.getId(), request);
        entityManager.flush();
        entityManager.clear();

        assertThat(calendars.findById(other.getId()).orElseThrow().getRoommateCalendarCategory().getId()).isEqualTo(original.getId());
        assertThat(categories.findById(original.getId()).orElseThrow().getName()).isEqualTo("새 카테고리");
        assertThat(calendarService.findCalendarDetail(REQUESTER_ID, roommates.getId(), calendar.getId(), null)
                .getCalendarCategory().getColor()).isEqualTo("#FF0000");
    }

    private void assertCategoryRejected(RoommateCalendar master, RepeatCalendarModifyType type, Long categoryId) {
        long calendarCount = calendars.count();
        assertThatThrownBy(() -> calendarService.modifyRepeat(REQUESTER_ID, master.getId(), roommates,
                modifyRequest(type, categoryId)))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_CATEGORY_NOT_FOUND));
        assertThat(master.getTitle()).isEqualTo("기존 일정");
        assertThat(calendars.count()).isEqualTo(calendarCount);
    }

    private RoommateCalendarCategory selectedCategory() {
        RoommateCalendarCategory selected = RoommateCalendarCategory.builder().name("선택 카테고리").build();
        entityManager.persist(selected);
        RoommateCalendarColor selectedColor = RoommateCalendarColor.builder().color("#FF0000").build();
        entityManager.persist(selectedColor);
        entityManager.persist(RoommateCalendarCategoryColor.builder().myRoommate(roommates)
                .roommateCalendarCategory(selected).roommateCalendarColor(selectedColor).build());
        return selected;
    }

    private void persistRepeat(RoommateCalendar master) {
        entityManager.persist(RepeatRoommateCalendar.builder().roommateCalendar(master)
                .repeatType(RepeatType.WEEKLY).endDate(master.getEndDate().plusWeeks(8)).build());
    }

    private RepeatCalendarModifyDto.Request modifyRequest(RepeatCalendarModifyType type, Long categoryId) {
        LocalDateTime start = LocalDateTime.of(2026, 12, 22, 10, 0);
        RepeatCalendarModifyDto.Request request = new RepeatCalendarModifyDto.Request();
        request.setModifyType(type);
        request.setCategoryId(categoryId);
        request.setCalendar(CalendarDto.CalendarInfoDto.builder().myRoommateId(roommates.getId())
                .title("수정 일정").contents("수정 내용").startDate(start).endDate(start.plusHours(1))
                .isAllDay(false).build());
        request.setMemberIds(List.of(REQUESTER_ID));
        request.setRepeatInfo(RepeatCalendarDto.RepeatCalendarInfo.builder()
                .repeatType(RepeatType.WEEKLY).endDate(start.plusWeeks(8)).build());
        RepeatCalendarModifyDto.OriginalCalendar original = new RepeatCalendarModifyDto.OriginalCalendar();
        original.setStartDate(start);
        original.setEndDate(start.plusHours(1));
        request.setOriginalCalendar(original);
        return request;
    }

    private RoommateCalendarCategory createCategory() {
        roommateService.createCalendarType(request(), REQUESTER_ID);
        return categories.findAll().stream().filter(category -> category.getName().equals("새 카테고리"))
                .findFirst().orElseThrow();
    }

    private CalendarSaveCategoryDto.Request request() {
        return new CalendarSaveCategoryDto.Request("새 카테고리", color.getId());
    }

    private RoommateCalendar schedule(RoommateCalendarCategory category) {
        RoommateCalendar calendar = RoommateCalendar.builder().myRoommate(roommates).memberId(REQUESTER_ID)
                .roommateCalendarCategory(category).title("기존 일정").contents("유지할 일정")
                .startDate(LocalDateTime.of(2026, 12, 15, 10, 0)).endDate(LocalDateTime.of(2026, 12, 15, 11, 0))
                .isAllDay(false).build();
        entityManager.persist(calendar);
        return calendar;
    }

    private void authenticate(Long memberId) {
        PrincipalDetails principal = new PrincipalDetails(new MemberPrincipalDto(memberId, "test", LoginProviderType.KAKAO, MemberRole.USER));
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities()));
    }
}
