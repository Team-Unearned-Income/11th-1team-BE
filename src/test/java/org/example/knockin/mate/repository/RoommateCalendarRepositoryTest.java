package org.example.knockin.mate.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.example.knockin.verification.entity.LoginProviderType;
import org.example.knockin.chat.entity.ChattingRequired;
import org.example.knockin.chat.entity.ChattingRequiredStatus;
import org.example.knockin.chat.entity.ChattingRoom;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.mate.entity.ExcludeRoommateCalendar;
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
import org.example.knockin.mate.repository.row.DailyCalendarMemberRow;
import org.example.knockin.mate.repository.row.DailyCalendarRow;
import org.example.knockin.mate.repository.row.MonthlyCalendarRow;
import org.example.knockin.mate.repository.row.RepeatCalendarExcludeRow;
import org.example.knockin.mate.repository.row.UpcomingCalendarRow;
import org.example.knockin.mate.repository.ExcludeRoommateCalendarRepository;
import org.example.knockin.mate.repository.RoommateCalendarMemberRepository;
import org.example.knockin.mate.repository.RoommateCalendarRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = MyRoommateRepositoryTest.JpaTestConfiguration.class)
@DisplayName("룸메이트 캘린더 리포지토리")
class RoommateCalendarRepositoryTest {

    @Autowired
    private RoommateCalendarRepository roommateCalendarRepository;

    @Autowired
    private RoommateCalendarMemberRepository roommateCalendarMemberRepository;

    @Autowired
    private ExcludeRoommateCalendarRepository excludeRoommateCalendarRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("특정일 일정 후보 조회 시 일반 일정과 활성 반복 마스터와 담당자와 제외일을 벌크로 조회한다")
    void findDailyCalendarListReturnsBasicRepeatMembersAndExcludes() {
        // Given
        Member requester = persistMember("calendar-requester", "요청자");
        Member requestee = persistMember("calendar-requestee", "요청받은 사람");
        MyRoommate myRoommate = persistMyRoommate(requester, requestee);
        RoommateCalendarCategory category = persistCategory("청소");
        RoommateCalendar basicCalendar = persistCalendar(
                myRoommate,
                requester,
                category,
                "장보기",
                "저녁 재료",
                LocalDateTime.of(2026, 7, 12, 9, 0),
                LocalDateTime.of(2026, 7, 12, 10, 0),
                false
        );
        RoommateCalendar repeatMaster = persistCalendar(
                myRoommate,
                requester,
                category,
                "청소",
                "거실 청소",
                LocalDateTime.of(2026, 7, 5, 14, 0),
                LocalDateTime.of(2026, 7, 5, 16, 0),
                false
        );
        RepeatRoommateCalendar repeatCalendar = persistRepeatCalendar(
                repeatMaster,
                LocalDateTime.of(2026, 7, 26, 16, 0),
                RepeatType.WEEKLY
        );
        persistCalendarMember(basicCalendar, requester);
        persistCalendarMember(repeatMaster, requester);
        persistCalendarMember(repeatMaster, requestee);
        persistExclude(repeatCalendar, LocalDateTime.of(2026, 7, 12, 14, 0));
        entityManager.flush();
        entityManager.clear();

        LocalDateTime from = LocalDateTime.of(2026, 7, 12, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 7, 13, 0, 0);

        // When
        List<DailyCalendarRow> calendars = roommateCalendarRepository.findDailyCalendarList(myRoommate.getId(), from, to);
        List<DailyCalendarMemberRow> members = roommateCalendarMemberRepository.findDailyCalendarMembers(
                List.of(basicCalendar.getId(), repeatMaster.getId())
        );
        List<RepeatCalendarExcludeRow> excludes = excludeRoommateCalendarRepository.findRepeatCalendarExcludes(
                List.of(repeatCalendar.getId())
        );
        List<MonthlyCalendarRow> monthlyCalendars = roommateCalendarRepository.findMonthlyCalendarList(myRoommate.getId(), from, to);

        // Then
        assertThat(calendars)
                .extracting(DailyCalendarRow::calendarId, DailyCalendarRow::repeatCalendarId, DailyCalendarRow::repeatEndDate, DailyCalendarRow::repeatType)
                .containsExactly(
                        tuple(repeatMaster.getId(), repeatCalendar.getId(), LocalDateTime.of(2026, 7, 26, 16, 0), RepeatType.WEEKLY),
                        tuple(basicCalendar.getId(), null, null, null)
                );
        assertThat(members)
                .extracting(DailyCalendarMemberRow::calendarId, DailyCalendarMemberRow::memberId)
                .containsExactly(
                        tuple(basicCalendar.getId(), requester.getId()),
                        tuple(repeatMaster.getId(), requester.getId()),
                        tuple(repeatMaster.getId(), requestee.getId())
                );
        assertThat(excludes)
                .extracting(RepeatCalendarExcludeRow::repeatCalendarId, RepeatCalendarExcludeRow::excludeAt)
                .containsExactly(tuple(repeatCalendar.getId(), LocalDateTime.of(2026, 7, 12, 14, 0)));
        assertThat(monthlyCalendars)
                .extracting(MonthlyCalendarRow::calendarId, MonthlyCalendarRow::startDate, MonthlyCalendarRow::endDate,
                        MonthlyCalendarRow::repeatCalendarId, MonthlyCalendarRow::repeatEndDate, MonthlyCalendarRow::repeatType)
                .containsExactly(
                        tuple(repeatMaster.getId(), LocalDateTime.of(2026, 7, 5, 14, 0), LocalDateTime.of(2026, 7, 5, 16, 0),
                                repeatCalendar.getId(), LocalDateTime.of(2026, 7, 26, 16, 0), RepeatType.WEEKLY),
                        tuple(basicCalendar.getId(), LocalDateTime.of(2026, 7, 12, 9, 0), LocalDateTime.of(2026, 7, 12, 10, 0),
                                null, null, null)
                );
    }

    @Test
    @DisplayName("조회 시작 전에 시작한 마지막 장기 반복 회차도 일정 후보로 반환한다")
    void findDailyCalendarListIncludesOverlappingLastRepeatOccurrence() {
        Member owner = persistMember("long-repeat-owner", "작성자");
        Member roommate = persistMember("long-repeat-roommate", "룸메이트");
        MyRoommate relationship = persistMyRoommate(owner, roommate);
        RoommateCalendarCategory category = persistCategory("여행");
        RoommateCalendar master = persistCalendar(
                relationship, owner, category, "장기 일정", "마지막 회차가 조회일과 겹침",
                LocalDateTime.of(2026, 7, 1, 0, 0), LocalDateTime.of(2026, 7, 5, 0, 0), false);
        RepeatRoommateCalendar repeat = persistRepeatCalendar(
                master, LocalDateTime.of(2026, 7, 1, 0, 0), RepeatType.WEEKLY);
        entityManager.flush();
        entityManager.clear();

        LocalDateTime from = LocalDateTime.of(2026, 7, 3, 0, 0);
        List<DailyCalendarRow> rows = roommateCalendarRepository.findDailyCalendarList(
                relationship.getId(), from, from.plusDays(1));

        assertThat(rows).extracting(DailyCalendarRow::calendarId).contains(master.getId());
    }

    @Test
    @DisplayName("조회 시작 시각과 같은 자정의 0분 일정 후보를 반환한다")
    void findDailyCalendarListIncludesZeroDurationAtRangeStart() {
        Member owner = persistMember("zero-owner", "작성자");
        Member roommate = persistMember("zero-roommate", "룸메이트");
        MyRoommate relationship = persistMyRoommate(owner, roommate);
        RoommateCalendarCategory category = persistCategory("기타");
        LocalDateTime midnight = LocalDateTime.of(2026, 7, 3, 0, 0);
        RoommateCalendar calendar = persistCalendar(
                relationship, owner, category, "알림", "0분 일정", midnight, midnight, false);
        entityManager.flush();
        entityManager.clear();

        List<DailyCalendarRow> rows = roommateCalendarRepository.findDailyCalendarList(
                relationship.getId(), midnight, midnight.plusDays(1));

        assertThat(rows).extracting(DailyCalendarRow::calendarId).contains(calendar.getId());
    }

    @Test
    @DisplayName("상세 및 목록 조회는 해당 룸메이트 관계의 일정과 최신 카테고리 색상을 반환한다")
    void findDetailAndListsScopeCalendarAndLatestColorToRelationship() {
        Member owner = persistMember("detail-owner", "작성자");
        Member roommate = persistMember("detail-roommate", "룸메이트");
        Member otherOwner = persistMember("detail-other-owner", "다른 작성자");
        Member otherRoommate = persistMember("detail-other-roommate", "다른 룸메이트");
        MyRoommate relationship = persistMyRoommate(owner, roommate);
        MyRoommate otherRelationship = persistMyRoommate(otherOwner, otherRoommate);
        RoommateCalendarCategory sharedCategory = persistCategory("청소");
        RoommateCalendarCategory legacyCategory = persistCategory("기타");
        LocalDateTime start = LocalDateTime.of(2026, 7, 12, 9, 0);
        LocalDateTime end = start.plusHours(1);
        RoommateCalendar calendar = persistCalendar(relationship, owner, sharedCategory, "청소", "거실", start, end, false);
        RoommateCalendar legacyCalendar = persistCalendar(relationship, owner, legacyCategory, "장보기", "저녁 재료", start, end, false);
        RoommateCalendar deletedCalendar = persistCalendar(relationship, owner, sharedCategory, "삭제 일정", "메모", start, end, false);
        RoommateCalendar otherCalendar = persistCalendar(otherRelationship, otherOwner, sharedCategory, "다른 관계의 일정", "메모", start, end, false);
        RepeatRoommateCalendar repeat = persistRepeatCalendar(calendar, null, RepeatType.WEEKLY);
        persistCategoryColor(relationship, sharedCategory, "#FFFF00");
        persistCategoryColor(relationship, sharedCategory, "#0000FF");
        persistCategoryColor(otherRelationship, sharedCategory, "#FF0000");
        persistCategoryColor(otherRelationship, legacyCategory, "#00FF00");
        deletedCalendar.softDelete();
        entityManager.flush();
        entityManager.clear();

        assertThat(roommateCalendarRepository.findDetail(relationship.getId(), calendar.getId()))
                .hasValueSatisfying(detail -> {
                    assertThat(detail.categoryColor()).isEqualTo("#0000FF");
                    assertThat(detail.repeatCalendarId()).isEqualTo(repeat.getId());
                    assertThat(detail.repeatEndDate()).isNull();
                    assertThat(detail.repeatType()).isEqualTo(RepeatType.WEEKLY);
                });
        assertThat(roommateCalendarRepository.findDetail(relationship.getId(), legacyCalendar.getId()))
                .hasValueSatisfying(detail -> assertThat(detail.categoryColor()).isNull());
        assertThat(roommateCalendarRepository.findDetail(relationship.getId(), otherCalendar.getId())).isEmpty();
        assertThat(roommateCalendarRepository.findDetail(otherRelationship.getId(), otherCalendar.getId())).isPresent();
        assertThat(roommateCalendarRepository.findDetail(relationship.getId(), deletedCalendar.getId())).isEmpty();

        LocalDateTime dayStart = start.toLocalDate().atStartOfDay();
        assertThat(roommateCalendarRepository.findDailyCalendarList(relationship.getId(), dayStart, dayStart.plusDays(1)))
                .extracting(DailyCalendarRow::calendarId, DailyCalendarRow::categoryId,
                        DailyCalendarRow::categoryName, DailyCalendarRow::categoryColor)
                .containsExactly(
                        tuple(calendar.getId(), sharedCategory.getId(), "청소", "#0000FF"),
                        tuple(legacyCalendar.getId(), legacyCategory.getId(), "기타", null)
                );

        assertThat(roommateCalendarRepository.findUpcomingCalendarList(relationship.getId(), dayStart, dayStart.plusDays(14)))
                .containsExactly(
                        new UpcomingCalendarRow(calendar.getId(), "청소", start, end, "#0000FF",
                                repeat.getId(), null, RepeatType.WEEKLY, false),
                        new UpcomingCalendarRow(legacyCalendar.getId(), "장보기", start, end, null, null, null, null, false)
                );

        LocalDateTime monthStart = dayStart.withDayOfMonth(1);
        assertThat(roommateCalendarRepository.findMonthlyCalendarList(relationship.getId(), monthStart, monthStart.plusMonths(1)))
                .extracting(MonthlyCalendarRow::calendarId, MonthlyCalendarRow::color)
                .containsExactly(
                        tuple(calendar.getId(), "#0000FF"),
                        tuple(legacyCalendar.getId(), null)
                );

        entityManager.find(MyRoommate.class, otherRelationship.getId()).softDelete();
        entityManager.flush();
        assertThat(roommateCalendarRepository.findDetail(otherRelationship.getId(), otherCalendar.getId())).isEmpty();

        LocalDateTime nextOccurrence = start.plusWeeks(1).toLocalDate().atStartOfDay();
        assertThat(roommateCalendarRepository.findUpcomingCalendarList(relationship.getId(), nextOccurrence, nextOccurrence.plusDays(1)))
                .extracting(UpcomingCalendarRow::calendarId)
                .containsExactly(calendar.getId());
        assertThat(roommateCalendarRepository.findDailyCalendarList(relationship.getId(), nextOccurrence, nextOccurrence.plusDays(1)))
                .extracting(DailyCalendarRow::calendarId)
                .containsExactly(calendar.getId());
    }

    @Test
    @DisplayName("일별·월별 조회는 시작일의 종일 일정과 자정의 0분 일정을 포함하고 자정에 끝난 전날 일반 일정은 제외한다")
    void findCalendarListsIncludeAllDayCalendarAtRangeStart() {
        Member owner = persistMember("monthly-owner", "작성자");
        MyRoommate relationship = persistMyRoommate(owner, persistMember("monthly-roommate", "룸메이트"));
        RoommateCalendarCategory category = persistCategory("기타");
        persistCategoryColor(relationship, category, "#FFFFFF");
        LocalDateTime from = LocalDate.of(2028, 2, 1).atStartOfDay();
        LocalDateTime to = from.plusMonths(1);
        RoommateCalendar spanningAllDay = persistCalendar(
                relationship, owner, category, "전날부터 이어진 종일 일정", null, from.minusDays(1), from, true);
        persistCalendar(relationship, owner, category, "전월 일정", null, from.minusHours(1), from, false);
        RoommateCalendar midnightPoint = persistCalendar(
                relationship, owner, category, "자정의 0분 일정", null, from, from, false);
        RoommateCalendar allDay = persistCalendar(relationship, owner, category, "하루 종일", null, from, from, true);
        persistCalendar(relationship, owner, category, "다음 달 일정", null, to, to, true);

        assertThat(roommateCalendarRepository.findDailyCalendarList(relationship.getId(), from, from.plusDays(1)))
                .extracting(DailyCalendarRow::calendarId, DailyCalendarRow::isAllDay, DailyCalendarRow::categoryColor)
                .containsExactly(
                        tuple(spanningAllDay.getId(), true, "#FFFFFF"),
                        tuple(midnightPoint.getId(), false, "#FFFFFF"),
                        tuple(allDay.getId(), true, "#FFFFFF")
                );
        assertThat(roommateCalendarRepository.findMonthlyCalendarList(relationship.getId(), from, to))
                .extracting(MonthlyCalendarRow::calendarId, MonthlyCalendarRow::isAllDay, MonthlyCalendarRow::color)
                .containsExactly(
                        tuple(spanningAllDay.getId(), true, "#FFFFFF"),
                        tuple(midnightPoint.getId(), false, "#FFFFFF"),
                        tuple(allDay.getId(), true, "#FFFFFF")
                );
    }

    private Member persistMember(String providerId, String name) {
        Member member = Member.builder()
                .providerType(LoginProviderType.KAKAO)
                .providerId(providerId)
                .role(MemberRole.USER)
                .isDelete(false)
                .build();
        entityManager.persist(member);
        entityManager.persist(BasicInformation.builder()
                .member(member)
                .name(name)
                .birth(LocalDate.of(2000, 1, 1))
                .gender(Gender.MALE)
                .email(providerId + "@test.com")
                .build());
        return member;
    }

    private MyRoommate persistMyRoommate(Member requester, Member requestee) {
        ChattingRequired chattingRequired = ChattingRequired.builder()
                .requesterId(requester.getId())
                .requesteeId(requestee.getId())
                .status(ChattingRequiredStatus.ACCEPTED)
                .build();
        entityManager.persist(chattingRequired);

        ChattingRoom chattingRoom = ChattingRoom.builder()
                .chattingRequired(chattingRequired)
                .build();
        entityManager.persist(chattingRoom);

        RoommateMatchingRequired matchingRequired = RoommateMatchingRequired.builder()
                .requesterId(requester.getId())
                .requesteeId(requestee.getId())
                .chattingRoomId(chattingRoom.getId())
                .status(RoommateRequiredStatus.ACCEPTED)
                .build();
        entityManager.persist(matchingRequired);

        MyRoommate myRoommate = MyRoommate.builder()
                .roommateMatchingRequired(matchingRequired)
                .isDeleted(false)
                .build();
        entityManager.persist(myRoommate);
        return myRoommate;
    }

    private RoommateCalendarCategory persistCategory(String name) {
        RoommateCalendarCategory category = RoommateCalendarCategory.builder()
                .name(name)
                .isDeleted(false)
                .build();
        entityManager.persist(category);
        return category;
    }

    private void persistCategoryColor(MyRoommate myRoommate, RoommateCalendarCategory category, String colorCode) {
        RoommateCalendarColor color = RoommateCalendarColor.builder().color(colorCode).build();
        entityManager.persist(color);
        entityManager.persist(RoommateCalendarCategoryColor.builder()
                .myRoommate(myRoommate)
                .roommateCalendarCategory(category)
                .roommateCalendarColor(color)
                .build());
    }

    private RoommateCalendar persistCalendar(
            MyRoommate myRoommate,
            Member owner,
            RoommateCalendarCategory category,
            String title,
            String contents,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean isAllDay
    ) {
        RoommateCalendar calendar = RoommateCalendar.builder()
                .myRoommate(myRoommate)
                .memberId(owner.getId())
                .roommateCalendarCategory(category)
                .title(title)
                .contents(contents)
                .startDate(startDate)
                .endDate(endDate)
                .isAllDay(isAllDay)
                .isDeleted(false)
                .build();
        entityManager.persist(calendar);
        return calendar;
    }

    private RepeatRoommateCalendar persistRepeatCalendar(RoommateCalendar calendar, LocalDateTime endDate, RepeatType repeatType) {
        RepeatRoommateCalendar repeatCalendar = RepeatRoommateCalendar.builder()
                .roommateCalendar(calendar)
                .endDate(endDate)
                .repeatType(repeatType)
                .build();
        entityManager.persist(repeatCalendar);
        return repeatCalendar;
    }

    private void persistCalendarMember(RoommateCalendar calendar, Member member) {
        entityManager.persist(RoommateCalendarMember.of(calendar, member.getId()));
    }

    private void persistExclude(RepeatRoommateCalendar repeatCalendar, LocalDateTime excludeAt) {
        entityManager.persist(ExcludeRoommateCalendar.builder()
                .repeatRoommateCalendar(repeatCalendar)
                .excludeAt(excludeAt)
                .build());
    }
}
