package org.example.knockin.mate.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MyRoommateErrorCode;
import org.example.knockin.mate.dto.CalendarDto;
import org.example.knockin.mate.dto.CalendarEditDto;
import org.example.knockin.mate.event.DailyCalendarMemberDto;
import org.example.knockin.mate.dto.MyRoommateCalendarDetailDto;
import org.example.knockin.mate.dto.MyRoommateDailyCalendarListDto;
import org.example.knockin.mate.dto.MyRoommateMonthlyCalendarListDto;
import org.example.knockin.mate.event.MyRoommateUpcomingCalendarListDto;
import org.example.knockin.mate.dto.RepeatCalendarDto;
import org.example.knockin.mate.dto.RepeatCalendarModifyDto;
import org.example.knockin.mate.dto.RepeatCalendarModifyType;
import org.example.knockin.mate.entity.ExcludeRoommateCalendar;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RepeatRoommateCalendar;
import org.example.knockin.mate.entity.RepeatType;
import org.example.knockin.mate.entity.RoommateCalendar;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.example.knockin.mate.entity.RoommateCalendarMember;
import org.example.knockin.mate.entity.RoommateCalendarMemberId;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.entity.RoommateRequiredStatus;
import org.example.knockin.mate.repository.ExcludeRoommateCalendarRepository;
import org.example.knockin.mate.repository.RepeatRoommateCalendarRepository;
import org.example.knockin.mate.repository.RoommateCalendarCategoryRepository;
import org.example.knockin.mate.repository.RoommateCalendarCategoryColorRepository;
import org.example.knockin.mate.repository.RoommateCalendarMemberRepository;
import org.example.knockin.mate.repository.RoommateCalendarRepository;
import org.example.knockin.mate.repository.row.CalendarDetailRow;
import org.example.knockin.mate.repository.row.DailyCalendarMemberRow;
import org.example.knockin.mate.repository.row.DailyCalendarRow;
import org.example.knockin.mate.repository.row.MonthlyCalendarRow;
import org.example.knockin.mate.repository.row.RepeatCalendarExcludeRow;
import org.example.knockin.mate.repository.row.UpcomingCalendarRow;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.event.MemberMateQueryEventListener;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.example.knockin.member.service.impl.MemberMateQueryService;
import org.example.knockin.support.ChatEventTestPublisher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("룸메이트 캘린더 서비스")
class CalendarServiceImplTest {

    @Mock
    private RoommateCalendarCategoryRepository roommateCalendarCategoryRepository;

    @Mock
    private RoommateCalendarRepository roommateCalendarRepository;

    @Mock
    private RoommateCalendarMemberRepository roommateCalendarMemberRepository;

    @Mock
    private RepeatRoommateCalendarRepository repeatRoommateCalendarRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private ExcludeRoommateCalendarRepository excludeRoommateCalendarRepository;

    @Mock
    private RoommateCalendarCategoryColorRepository categoryColors;

    private CalendarServiceImpl calendarService;
    private ChatEventTestPublisher eventPublisher;

    @AfterEach
    void closeEvents() {
        eventPublisher.close();
    }

    @BeforeEach
    void setUp() {
        eventPublisher = new ChatEventTestPublisher(new MemberMateQueryEventListener(
                new MemberMateQueryService(memberRepository, null, null)));
        calendarService = new CalendarServiceImpl(
                new RoommateCalendarCategoryServiceImpl(roommateCalendarCategoryRepository, categoryColors),
                new RoommateCalendarServiceImpl(roommateCalendarRepository),
                new RoommateCalendarMemberServiceImpl(roommateCalendarMemberRepository, eventPublisher),
                new RepeatRoommateCalendarServiceImpl(repeatRoommateCalendarRepository),
                eventPublisher,
                new ExcludeRoommateCalendarServiceImpl(excludeRoommateCalendarRepository)
        );
    }

    @Test
    @DisplayName("일반 일정 저장 시 기존 카테고리를 연결하고 일정과 담당자를 저장한다")
    void saveBasicCalendarReusesCategoryAndSavesMembers() {
        // Given
        Long requesterId = 1L;
        Long requesteeId = 2L;
        MyRoommate myRoommate = myRoommate(10L, requesterId, requesteeId);
        RoommateCalendarCategory category = RoommateCalendarCategory.builder().id(20L).name("생활").build();
        CalendarDto.Request request = calendarSaveRequest(
                calendarInfo("장보기", "저녁 재료 사오기",
                        LocalDateTime.of(2026, 7, 4, 10, 0), LocalDateTime.of(2026, 7, 4, 11, 0)),
                category.getId(),
                List.of(requesterId, requesteeId)
        );
        given(roommateCalendarCategoryRepository.findByIdAndIsDeletedFalse(category.getId())).willReturn(Optional.of(category));
        given(roommateCalendarRepository.save(any(RoommateCalendar.class)))
                .willAnswer(invocation -> savedCalendar(100L, invocation.getArgument(0)));

        // When
        CalendarDto.Response response = calendarService.saveBasic(requesterId, myRoommate, request);

        // Then
        verify(roommateCalendarCategoryRepository, never()).save(any(RoommateCalendarCategory.class));

        ArgumentCaptor<RoommateCalendar> calendarCaptor = ArgumentCaptor.forClass(RoommateCalendar.class);
        verify(roommateCalendarRepository).save(calendarCaptor.capture());
        RoommateCalendar savedCalendar = calendarCaptor.getValue();
        assertThat(savedCalendar.getMyRoommate()).isSameAs(myRoommate);
        assertThat(savedCalendar.getMemberId()).isEqualTo(requesterId);
        assertThat(savedCalendar.getRoommateCalendarCategory()).isSameAs(category);
        assertThat(savedCalendar.getTitle()).isEqualTo("장보기");
        assertThat(savedCalendar.getContents()).isEqualTo("저녁 재료 사오기");
        assertThat(savedCalendar.getStartDate()).isEqualTo(LocalDateTime.of(2026, 7, 4, 10, 0));
        assertThat(savedCalendar.getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 4, 11, 0));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<RoommateCalendarMember>> membersCaptor = ArgumentCaptor.forClass(List.class);
        verify(roommateCalendarMemberRepository).saveAll(membersCaptor.capture());
        assertThat(membersCaptor.getValue())
                .extracting(RoommateCalendarMember::getMemberId)
                .containsExactly(requesterId, requesteeId);
        assertThat(membersCaptor.getValue())
                .extracting(member -> member.getRoommateCalendar().getId())
                .containsExactly(100L, 100L);
        assertThat(membersCaptor.getValue())
                .extracting(member -> member.getId().getRoommateCalendarId())
                .containsExactly(100L, 100L);
        assertThat(response.getUpdatedAt()).isNotNull();
        verify(repeatRoommateCalendarRepository, never()).save(any(RepeatRoommateCalendar.class));
    }

    @Test
    @DisplayName("일반 일정 저장 시 룸메이트 구성원이 아닌 담당자가 포함되면 접근 거부 예외를 던지고 담당자를 저장하지 않는다")
    void saveBasicThrowsWhenMemberIdsContainNonRoommateMember() {
        // Given
        Long requesterId = 1L;
        Long requesteeId = 2L;
        Long nonRoommateMemberId = 999L;
        MyRoommate myRoommate = myRoommate(10L, requesterId, requesteeId);
        RoommateCalendarCategory category = RoommateCalendarCategory.builder().id(20L).name("생활").build();
        given(roommateCalendarCategoryRepository.findByIdAndIsDeletedFalse(category.getId())).willReturn(Optional.of(category));

        // When & Then
        assertThatThrownBy(() -> calendarService.saveBasic(requesterId, myRoommate, calendarSaveRequest(
                calendarInfo("장보기", "저녁 재료 사오기",
                        LocalDateTime.of(2026, 7, 4, 10, 0), LocalDateTime.of(2026, 7, 4, 11, 0)),
                category.getId(),
                List.of(requesterId, nonRoommateMemberId)
        )))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_ACCESS_DENIED));
        verify(roommateCalendarMemberRepository, never()).saveAll(any());
        verify(repeatRoommateCalendarRepository, never()).save(any(RepeatRoommateCalendar.class));
    }

    @Test
    @DisplayName("반복 일정 저장 시 기존 카테고리를 연결하고 일정과 담당자와 반복 정보를 저장한다")
    void saveRepeatCalendarReusesCategoryAndSavesMembersAndRepeatInfo() {
        // Given
        Long requesterId = 1L;
        Long requesteeId = 2L;
        MyRoommate myRoommate = myRoommate(10L, requesterId, requesteeId);
        RoommateCalendarCategory category = RoommateCalendarCategory.builder().id(20L).name("청소").build();
        RepeatCalendarDto.Request request = repeatCalendarRequest(
                "청소",
                "거실 청소하기",
                LocalDateTime.of(2026, 7, 4, 9, 0),
                LocalDateTime.of(2026, 7, 4, 10, 0),
                category.getId(),
                LocalDateTime.of(2026, 8, 1, 10, 0),
                RepeatType.WEEKLY,
                List.of(requesterId, requesteeId)
        );
        given(roommateCalendarCategoryRepository.findByIdAndIsDeletedFalse(category.getId())).willReturn(Optional.of(category));
        given(roommateCalendarRepository.save(any(RoommateCalendar.class)))
                .willAnswer(invocation -> savedCalendar(200L, invocation.getArgument(0)));

        // When
        RepeatCalendarDto.Response response = calendarService.saveRepeat(requesteeId, myRoommate, request);

        // Then
        verify(roommateCalendarCategoryRepository, never()).save(any(RoommateCalendarCategory.class));

        ArgumentCaptor<RoommateCalendar> calendarCaptor = ArgumentCaptor.forClass(RoommateCalendar.class);
        verify(roommateCalendarRepository).save(calendarCaptor.capture());
        RoommateCalendar savedCalendar = calendarCaptor.getValue();
        assertThat(savedCalendar.getMyRoommate()).isSameAs(myRoommate);
        assertThat(savedCalendar.getMemberId()).isEqualTo(requesteeId);
        assertThat(savedCalendar.getRoommateCalendarCategory()).isSameAs(category);
        assertThat(savedCalendar.getTitle()).isEqualTo("청소");
        assertThat(savedCalendar.getContents()).isEqualTo("거실 청소하기");
        assertThat(savedCalendar.getStartDate()).isEqualTo(LocalDateTime.of(2026, 7, 4, 9, 0));
        assertThat(savedCalendar.getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 4, 10, 0));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<RoommateCalendarMember>> membersCaptor = ArgumentCaptor.forClass(List.class);
        verify(roommateCalendarMemberRepository).saveAll(membersCaptor.capture());
        assertThat(membersCaptor.getValue())
                .extracting(RoommateCalendarMember::getMemberId)
                .containsExactly(requesterId, requesteeId);
        assertThat(membersCaptor.getValue())
                .extracting(member -> member.getRoommateCalendar().getId())
                .containsExactly(200L, 200L);

        ArgumentCaptor<RepeatRoommateCalendar> repeatCaptor = ArgumentCaptor.forClass(RepeatRoommateCalendar.class);
        verify(repeatRoommateCalendarRepository).save(repeatCaptor.capture());
        assertThat(repeatCaptor.getValue().getRoommateCalendar().getId()).isEqualTo(200L);
        assertThat(repeatCaptor.getValue().getEndDate()).isEqualTo(LocalDateTime.of(2026, 8, 1, 10, 0));
        assertThat(repeatCaptor.getValue().getRepeatType()).isEqualTo(RepeatType.WEEKLY);
        assertThat(response.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("반복 일정 저장 시 룸메이트 구성원이 아닌 담당자가 포함되면 접근 거부 예외를 던지고 담당자와 반복 정보를 저장하지 않는다")
    void saveRepeatThrowsWhenMemberIdsContainNonRoommateMember() {
        // Given
        Long requesterId = 1L;
        Long requesteeId = 2L;
        Long nonRoommateMemberId = 999L;
        MyRoommate myRoommate = myRoommate(10L, requesterId, requesteeId);
        RoommateCalendarCategory category = RoommateCalendarCategory.builder().id(20L).name("청소").build();
        given(roommateCalendarCategoryRepository.findByIdAndIsDeletedFalse(category.getId())).willReturn(Optional.of(category));

        // When & Then
        assertThatThrownBy(() -> calendarService.saveRepeat(requesterId, myRoommate, repeatCalendarRequest(
                "청소",
                "거실 청소하기",
                LocalDateTime.of(2026, 7, 4, 9, 0),
                LocalDateTime.of(2026, 7, 4, 10, 0),
                category.getId(),
                LocalDateTime.of(2026, 8, 1, 10, 0),
                RepeatType.WEEKLY,
                List.of(requesterId, nonRoommateMemberId)
        )))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_ACCESS_DENIED));
        verify(roommateCalendarMemberRepository, never()).saveAll(any());
        verify(repeatRoommateCalendarRepository, never()).save(any(RepeatRoommateCalendar.class));
    }

    @Test
    @DisplayName("작성자가 일반 일정의 상세 정보와 수정 권한을 조회한다")
    void findCalendarDetailReturnsBasicCalendarForOwner() {
        Long calendarId = 100L;
        LocalDateTime start = LocalDateTime.of(2026, 7, 12, 9, 0);
        CalendarDetailRow row = new CalendarDetailRow(calendarId, "장보기", "저녁 재료", start, start,
                1L, null, null, null, 20L, "생활", null, true);
        RoommateCalendar calendar = RoommateCalendar.builder().id(calendarId).build();
        given(roommateCalendarRepository.findDetail(10L, calendarId)).willReturn(Optional.of(row));
        given(roommateCalendarMemberRepository.findByRoommateCalendarId(calendarId))
                .willReturn(List.of(RoommateCalendarMember.of(calendar, 2L)));
        given(memberRepository.findAllWithNameRowById(List.of(2L)))
                .willReturn(List.of(new MemberWithNameRow(2L, "룸메이트")));

        MyRoommateCalendarDetailDto.Response response = calendarService.findCalendarDetail(1L, 10L, calendarId, null);

        assertThat(response.getPermission()).isTrue();
        assertThat(response.getCalendarBasicInfo().getCalendarId()).isEqualTo(calendarId);
        assertThat(response.getCalendarBasicInfo().getContents()).isEqualTo("저녁 재료");
        assertThat(response.getCalendarBasicInfo().getStartDate()).isEqualTo(start);
        assertThat(response.getCalendarBasicInfo().getEndDate()).isEqualTo(start);
        assertThat(response.getCalendarBasicInfo().getIsAllDay()).isTrue();
        assertThat(response.getCalendarBasicInfo().getRepeatType()).isNull();
        assertThat(response.getCalendarMembers()).extracting(
                MyRoommateCalendarDetailDto.CalendarMember::getMemberId,
                MyRoommateCalendarDetailDto.CalendarMember::getName
        ).containsExactly(tuple(2L, "룸메이트"));
        assertThat(response.getCalendarCategory().getCategoryId()).isEqualTo(20L);
        assertThat(response.getCalendarCategory().getColor()).isNull();
    }

    @Test
    @DisplayName("룸메이트에게 선택된 무기한 월간 반복 회차를 읽기 전용으로 반환한다")
    void findCalendarDetailReturnsSelectedRepeatOccurrenceForRoommate() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 31, 23, 0);
        CalendarDetailRow row = new CalendarDetailRow(100L, "청소", "공용 공간", start, start.plusHours(2),
                1L, 300L, LocalDateTime.of(2026, 9, 30, 18, 0), RepeatType.MONTHLY, 20L, "생활", "#FFFFFF", false);
        given(roommateCalendarRepository.findDetail(10L, 100L)).willReturn(Optional.of(row));

        MyRoommateCalendarDetailDto.Response response = calendarService.findCalendarDetail(2L, 10L, 100L, LocalDate.of(2026, 3, 31));

        assertThat(response.getPermission()).isFalse();
        assertThat(response.getCalendarBasicInfo().getStartDate()).isEqualTo(LocalDateTime.of(2026, 3, 31, 23, 0));
        assertThat(response.getCalendarBasicInfo().getEndDate()).isEqualTo(LocalDateTime.of(2026, 4, 1, 1, 0));
        assertThat(response.getCalendarBasicInfo().getIsAllDay()).isFalse();
        assertThat(response.getCalendarBasicInfo().getRepeatType()).isEqualTo(RepeatType.MONTHLY);
        assertThat(response.getCalendarBasicInfo().getRepeatEndDate()).isEqualTo(LocalDateTime.of(2026, 9, 30, 18, 0));
        assertThat(response.getCalendarCategory().getColor()).isEqualTo("#FFFFFF");
        assertThat(calendarService.findCalendarDetail(2L, 10L, 100L, null).getCalendarBasicInfo().getStartDate())
                .isEqualTo(start);
        assertThatThrownBy(() -> calendarService.findCalendarDetail(2L, 10L, 100L, LocalDate.of(2026, 2, 28)))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_NOT_FOUND));
    }

    @Test
    @DisplayName("삭제한 반복 회차와 종료일 뒤의 회차는 상세 조회할 수 없다")
    void findCalendarDetailRejectsExcludedAndExpiredOccurrences() {
        LocalDateTime start = LocalDateTime.of(2026, 7, 5, 9, 0);
        LocalDateTime excluded = start.plusWeeks(1);
        CalendarDetailRow row = new CalendarDetailRow(100L, "청소", "공용 공간", start, start.plusHours(1),
                1L, 300L, excluded, RepeatType.WEEKLY, 20L, "생활", null, false);
        given(roommateCalendarRepository.findDetail(10L, 100L)).willReturn(Optional.of(row));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L)))
                .willReturn(List.of(new RepeatCalendarExcludeRow(300L, excluded)));

        for (LocalDate date : List.of(excluded.toLocalDate(), excluded.plusWeeks(1).toLocalDate())) {
            assertThatThrownBy(() -> calendarService.findCalendarDetail(1L, 10L, 100L, date))
                    .isInstanceOfSatisfying(BusinessException.class,
                            exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_NOT_FOUND));
        }
        verifyNoInteractions(roommateCalendarMemberRepository, memberRepository);
    }

    @Test
    @DisplayName("내 룸메이트 관계에서 찾을 수 없는 일정을 조회하면 예외를 반환한다")
    void findCalendarDetailRejectsMissingCalendar() {
        given(roommateCalendarRepository.findDetail(10L, 100L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> calendarService.findCalendarDetail(1L, 10L, 100L, null))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_NOT_FOUND));
        verifyNoInteractions(roommateCalendarMemberRepository, memberRepository);
    }

    @Test
    @DisplayName("내 룸메이트가 있으면 캘린더 편집 폼에 반복 타입과 담당자 목록과 카테고리명을 반환한다")
    void getRoommateEditFormReturnsRepeatTypesMembersAndCategoryNamesWhenMyExists() {
        // Given
        Long requesterId = 1L;
        Long requesteeId = 2L;
        MyRoommate myRoommate = myRoommate(10L, requesterId, requesteeId);
        given(memberRepository.findAllWithNameRowById(List.of(requesterId, requesteeId)))
                .willReturn(List.of(
                        new MemberWithNameRow(requesterId, "요청자"),
                        new MemberWithNameRow(requesteeId, "요청받은 사람")
                ));

        // When
        CalendarEditDto.Response response = calendarService.getEditForm(requesteeId, myRoommate);

        // Then
        assertThat(response.getRepeatType()).containsExactly(RepeatType.WEEKLY, RepeatType.BI_WEEKLY, RepeatType.MONTHLY);
        assertThat(response.getMembers())
                .extracting(CalendarEditDto.MemberInfo::getMemberId, CalendarEditDto.MemberInfo::getName, CalendarEditDto.MemberInfo::getIsMe)
                .containsExactly(
                        tuple(requesterId, "요청자", false),
                        tuple(requesteeId, "요청받은 사람", true)
                );
        assertThat(response.getCategoryNames()).containsExactly("청소", "공과금", "기타");
        verify(memberRepository).findAllWithNameRowById(List.of(requesterId, requesteeId));
        verifyNoInteractions(roommateCalendarCategoryRepository, roommateCalendarRepository,
                roommateCalendarMemberRepository, repeatRoommateCalendarRepository);
    }

    @Test
    @DisplayName("특정일 일정 조회 시 일반 일정과 반복 회차의 담당자 및 카테고리를 반환한다")
    void findDailyListReturnsBasicAndRepeatOccurrenceWithMembersAndCategories() {
        // Given
        Long requesterId = 1L;
        Long requesteeId = 2L;
        MyRoommate myRoommate = myRoommate(10L, requesterId, requesteeId);
        LocalDateTime from = LocalDateTime.of(2026, 7, 12, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 7, 13, 0, 0);
        DailyCalendarRow basicCalendar = dailyCalendarRow(
                100L,
                "장보기",
                LocalDateTime.of(2026, 7, 12, 9, 0),
                LocalDateTime.of(2026, 7, 12, 9, 0),
                20L,
                "생활",
                null,
                null,
                null,
                null
        );
        DailyCalendarRow repeatCalendar = dailyCalendarRow(
                200L,
                "청소",
                LocalDateTime.of(2026, 7, 5, 14, 0),
                LocalDateTime.of(2026, 7, 5, 16, 0),
                21L,
                "청소",
                "#0000FF",
                300L,
                LocalDateTime.of(2026, 7, 26, 16, 0),
                RepeatType.WEEKLY
        );
        given(roommateCalendarRepository.findDailyCalendarList(myRoommate.getId(), from, to))
                .willReturn(List.of(basicCalendar, repeatCalendar));
        given(memberRepository.findAllWithNameRowById(List.of(requesterId, requesteeId)))
                .willReturn(List.of(new MemberWithNameRow(requesterId, "요청자"),
                        new MemberWithNameRow(requesteeId, "요청받은 사람")));
        given(roommateCalendarMemberRepository.findDailyCalendarMembers(List.of(100L, 200L)))
                .willReturn(List.of(
                        new DailyCalendarMemberRow(100L, requesterId),
                        new DailyCalendarMemberRow(200L, requesterId),
                        new DailyCalendarMemberRow(200L, requesteeId)
                ));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L))).willReturn(List.of());

        // When
        MyRoommateDailyCalendarListDto.Response response = calendarService.findDailyList(myRoommate, 2026, 7, 12);

        // Then
        assertThat(response.getTargetDay()).isEqualTo(LocalDateTime.of(2026, 7, 12, 0, 0).toLocalDate());
        assertThat(response.getCalendars()).hasSize(2);
        assertThat(response.getCalendars())
                .extracting(item -> item.getCalendarBasicInfo().getCalendarId(),
                        item -> item.getCalendarBasicInfo().getStartDate(),
                        item -> item.getCalendarBasicInfo().getEndDate(),
                        item -> item.getCalendarBasicInfo().getIsAllDay(),
                        item -> item.getCalendarBasicInfo().getRepeatType())
                .containsExactly(
                        tuple(100L, LocalDateTime.of(2026, 7, 12, 9, 0), LocalDateTime.of(2026, 7, 12, 9, 0), true, null),
                        tuple(200L, LocalDateTime.of(2026, 7, 12, 14, 0), LocalDateTime.of(2026, 7, 12, 16, 0), false, RepeatType.WEEKLY)
                );
        assertThat(response.getCalendars())
                .extracting(MyRoommateDailyCalendarListDto.CalendarItem::getCalendarCategory)
                .extracting(MyRoommateDailyCalendarListDto.CalendarCategory::getCategoryId,
                        MyRoommateDailyCalendarListDto.CalendarCategory::getName,
                        MyRoommateDailyCalendarListDto.CalendarCategory::getColor)
                .containsExactly(tuple(20L, "생활", null), tuple(21L, "청소", "#0000FF"));
        assertThat(response.getCalendars().get(1).getCalendarMembers())
                .extracting(MyRoommateDailyCalendarListDto.CalendarMember::getMemberId, MyRoommateDailyCalendarListDto.CalendarMember::getName)
                .containsExactly(
                        tuple(requesterId, "요청자"),
                        tuple(requesteeId, "요청받은 사람")
                );
        verify(roommateCalendarMemberRepository).findDailyCalendarMembers(List.of(100L, 200L));
        verify(excludeRoommateCalendarRepository).findRepeatCalendarExcludes(List.of(300L));
    }

    @Test
    @DisplayName("특정일 일정 조회 시 제외된 반복 발생분은 반환하지 않고 대체 단일 일정만 반환한다")
    void findDailyListSkipsExcludedRepeatOccurrence() {
        // Given
        Long requesterId = 1L;
        Long requesteeId = 2L;
        MyRoommate myRoommate = myRoommate(10L, requesterId, requesteeId);
        LocalDateTime from = LocalDateTime.of(2026, 7, 12, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 7, 13, 0, 0);
        DailyCalendarRow replacementCalendar = dailyCalendarRow(
                201L,
                "수정된 청소",
                LocalDateTime.of(2026, 7, 12, 12, 0),
                LocalDateTime.of(2026, 7, 12, 13, 0),
                21L,
                "청소",
                "#0000FF",
                null,
                null,
                null
        );
        DailyCalendarRow repeatCalendar = dailyCalendarRow(
                200L,
                "청소",
                LocalDateTime.of(2026, 7, 5, 14, 0),
                LocalDateTime.of(2026, 7, 5, 16, 0),
                21L,
                "청소",
                "#0000FF",
                300L,
                LocalDateTime.of(2026, 7, 26, 16, 0),
                RepeatType.WEEKLY
        );
        given(roommateCalendarRepository.findDailyCalendarList(myRoommate.getId(), from, to))
                .willReturn(List.of(replacementCalendar, repeatCalendar));
        given(memberRepository.findAllWithNameRowById(List.of(requesterId)))
                .willReturn(List.of(new MemberWithNameRow(requesterId, "요청자")));
        given(roommateCalendarMemberRepository.findDailyCalendarMembers(List.of(201L)))
                .willReturn(List.of(new DailyCalendarMemberRow(201L, requesterId)));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L)))
                .willReturn(List.of(new RepeatCalendarExcludeRow(300L, LocalDateTime.of(2026, 7, 12, 14, 0))));

        // When
        MyRoommateDailyCalendarListDto.Response response = calendarService.findDailyList(myRoommate, 2026, 7, 12);

        // Then
        assertThat(response.getTargetDay()).isEqualTo(LocalDateTime.of(2026, 7, 12, 0, 0).toLocalDate());
        assertThat(response.getCalendars()).hasSize(1);
        assertThat(response.getCalendars().getFirst().getCalendarBasicInfo().getCalendarId()).isEqualTo(201L);
        assertThat(response.getCalendars().getFirst().getCalendarBasicInfo().getStartDate()).isEqualTo(LocalDateTime.of(2026, 7, 12, 12, 0));
        assertThat(response.getCalendars().getFirst().getCalendarBasicInfo().getRepeatType()).isNull();
        verify(roommateCalendarMemberRepository).findDailyCalendarMembers(List.of(201L));
    }

    @Test
    @DisplayName("일별 조회는 자정의 하루 종일 반복 일정을 포함하고 같은 시각의 일정은 ID 순으로 반환한다")
    void findDailyListIncludesMidnightRepeatAndSortsTiesById() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L);
        LocalDateTime from = LocalDate.of(2028, 2, 29).atStartOfDay();
        LocalDateTime previous = from.minusMonths(1);
        given(roommateCalendarRepository.findDailyCalendarList(myRoommate.getId(), from, from.plusDays(1)))
                .willReturn(List.of(
                        dailyCalendarRow(200L, "청소", previous, previous, 20L, "생활", "#0000FF", 300L, from, RepeatType.MONTHLY),
                        dailyCalendarRow(100L, "장보기", from, from, 21L, "기타", "#FFFFFF", null, null, null)
                ));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L))).willReturn(List.of());

        MyRoommateDailyCalendarListDto.Response response = calendarService.findDailyList(myRoommate, 2028, 2, 29);

        assertThat(response.getCalendars())
                .extracting(item -> item.getCalendarBasicInfo().getCalendarId(),
                        item -> item.getCalendarBasicInfo().getStartDate(),
                        item -> item.getCalendarBasicInfo().getEndDate(),
                        item -> item.getCalendarBasicInfo().getIsAllDay(),
                        item -> item.getCalendarCategory().getColor())
                .containsExactly(
                        tuple(100L, from, from, true, "#FFFFFF"),
                        tuple(200L, from, from, true, "#0000FF")
                );
    }

    @Test
    @DisplayName("다가오는 일정은 제외 회차를 거른 뒤 회차 시작 시각과 ID순으로 개수를 제한하고 담당자를 한 번만 조회한다")
    void upcomingLimitsActualOccurrencesAndLoadsMembersForSelectedCalendars() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L);
        LocalDate start = LocalDate.of(2028, 2, 25);
        LocalDateTime from = start.atStartOfDay();
        LocalDateTime monthly = LocalDateTime.of(2028, 1, 29, 9, 0);
        LocalDateTime weekly = from.minusWeeks(2);
        given(roommateCalendarRepository.findUpcomingCalendarList(10L, from, from.plusDays(14)))
                .willReturn(List.of(
                        new UpcomingCalendarRow(300L, "제외 회차", monthly, monthly.plusHours(1), null,
                                30L, null, RepeatType.MONTHLY, false),
                        new UpcomingCalendarRow(200L, "청소", weekly, weekly, "#0000FF",
                                20L, from.plusWeeks(1), RepeatType.WEEKLY, true),
                        new UpcomingCalendarRow(100L, "장보기", from, from.plusHours(1), "#FF0000", null, null, null, false),
                        new UpcomingCalendarRow(400L, "후순위", from.plusDays(8), from.plusDays(8), null, null, null, null, true)
                ));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(30L, 20L)))
                .willReturn(List.of(new RepeatCalendarExcludeRow(30L, monthly.plusMonths(1))));
        given(roommateCalendarMemberRepository.findDailyCalendarMembers(List.of(100L, 200L)))
                .willReturn(List.of(new DailyCalendarMemberRow(100L, 1L),
                        new DailyCalendarMemberRow(200L, 1L), new DailyCalendarMemberRow(200L, 2L)));
        given(memberRepository.findAllWithNameRowById(List.of(1L, 2L)))
                .willReturn(List.of(new MemberWithNameRow(1L, "종민"), new MemberWithNameRow(2L, "수현")));

        var response = calendarService.findUpcomingList(myRoommate, start, start.plusDays(13), 3);

        List<DailyCalendarMemberDto> shoppingMembers = List.of(new DailyCalendarMemberDto(100L, 1L, "종민"));
        List<DailyCalendarMemberDto> cleaningMembers = List.of(
                new DailyCalendarMemberDto(200L, 1L, "종민"), new DailyCalendarMemberDto(200L, 2L, "수현"));
        assertThat(response.getCalendars()).containsExactly(
                new MyRoommateUpcomingCalendarListDto.CalendarItem(100L, "장보기", start, "#FF0000", shoppingMembers),
                new MyRoommateUpcomingCalendarListDto.CalendarItem(200L, "청소", start, "#0000FF", cleaningMembers),
                new MyRoommateUpcomingCalendarListDto.CalendarItem(200L, "청소", start.plusWeeks(1), "#0000FF", cleaningMembers)
        );
        verify(roommateCalendarMemberRepository).findDailyCalendarMembers(List.of(100L, 200L));
    }

    @Test
    @DisplayName("다가오는 일정은 전날부터 이어진 회차를 제외하고 종료일의 회차를 포함한다")
    void upcomingIncludesOnlyStartsInRangeAndHonorsSmallerCount() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L);
        LocalDate start = LocalDate.of(2028, 2, 28);
        LocalDateTime from = start.atStartOfDay();
        LocalDateTime previous = from.minusWeeks(2).minusHours(1);
        LocalDateTime lastDay = from.plusDays(1).plusHours(22);
        given(roommateCalendarRepository.findUpcomingCalendarList(10L, from, from.plusDays(2)))
                .willReturn(List.of(
                        new UpcomingCalendarRow(1L, "전날", previous, previous.plusHours(2), null, 10L, null, RepeatType.BI_WEEKLY, false),
                        new UpcomingCalendarRow(2L, "늦은 일정", lastDay.plusHours(1), lastDay.plusHours(2), null, null, null, null, false),
                        new UpcomingCalendarRow(3L, "종료일", lastDay, lastDay.plusHours(1), null, null, null, null, false)
                ));

        var response = calendarService.findUpcomingList(myRoommate, start, start.plusDays(1), 1);

        assertThat(response.getCalendars()).singleElement().satisfies(item -> {
            assertThat(item.getCalendarId()).isEqualTo(3L);
            assertThat(item.getTargetDate()).isEqualTo(start.plusDays(1));
            assertThat(item.getCalendarMembers()).isEmpty();
        });
    }

    @Test
    @DisplayName("다가오는 회차가 없으면 빈 목록을 반환하고 담당자를 조회하지 않는다")
    void upcomingSkipsMemberLookupWhenNoOccurrenceExists() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L);
        LocalDate day = LocalDate.of(2028, 2, 29);
        LocalDateTime january = LocalDate.of(2028, 1, 31).atStartOfDay();
        given(roommateCalendarRepository.findUpcomingCalendarList(10L, day.atStartOfDay(), day.plusDays(1).atStartOfDay()))
                .willReturn(List.of(new UpcomingCalendarRow(1L, "매월 31일", january, january, null, 10L, null, RepeatType.MONTHLY, true)));

        assertThat(calendarService.findUpcomingList(myRoommate, day, day, 3).getCalendars()).isEmpty();
        verifyNoInteractions(roommateCalendarMemberRepository, memberRepository);
    }

    @Test
    @DisplayName("일별 조회에서 모든 회차가 제외되면 담당자를 조회하지 않는다")
    void findDailyListSkipsMemberQueryWhenAllOccurrencesAreExcluded() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L);
        LocalDateTime from = LocalDate.of(2026, 7, 12).atStartOfDay();
        LocalDateTime previous = from.minusWeeks(1).plusHours(9);
        given(roommateCalendarRepository.findDailyCalendarList(myRoommate.getId(), from, from.plusDays(1)))
                .willReturn(List.of(dailyCalendarRow(200L, "청소", previous, previous.plusHours(1),
                        21L, "청소", "#0000FF", 300L, null, RepeatType.WEEKLY)));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L)))
                .willReturn(List.of(new RepeatCalendarExcludeRow(300L, previous.plusWeeks(1))));

        MyRoommateDailyCalendarListDto.Response response = calendarService.findDailyList(myRoommate, 2026, 7, 12);

        assertThat(response.getCalendars()).isEmpty();
        verifyNoInteractions(roommateCalendarMemberRepository, memberRepository);
    }

    @Test
    @DisplayName("일별 조회는 자정을 넘긴 격주 회차의 원래 시간을 유지하고 조회 경계에 닿기만 하는 일정은 제외한다")
    void findDailyListKeepsOriginalTimesForOverlappingOccurrencesOnly() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L);
        LocalDateTime from = LocalDate.of(2026, 7, 1).atStartOfDay();
        LocalDateTime to = from.plusDays(1);
        LocalDateTime previous = from.minusWeeks(2).minusHours(1);
        given(roommateCalendarRepository.findDailyCalendarList(myRoommate.getId(), from, to))
                .willReturn(List.of(
                        dailyCalendarRow(1L, "야간 일정", previous, previous.plusHours(2),
                                21L, "생활", "#FF0000", 10L, null, RepeatType.BI_WEEKLY),
                        dailyCalendarRow(2L, "전날 일정", previous, previous.plusHours(1),
                                21L, "생활", "#FF0000", 20L, null, RepeatType.BI_WEEKLY),
                        dailyCalendarRow(3L, "다음 날 일정", to, to.plusHours(1),
                                21L, "생활", "#FF0000", null, null, null)
                ));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(10L, 20L))).willReturn(List.of());

        MyRoommateDailyCalendarListDto.Response response = calendarService.findDailyList(myRoommate, 2026, 7, 1);

        assertThat(response.getCalendars())
                .extracting(item -> item.getCalendarBasicInfo().getCalendarId(),
                        item -> item.getCalendarBasicInfo().getStartDate(),
                        item -> item.getCalendarBasicInfo().getEndDate())
                .containsExactly(tuple(1L, from.minusHours(1), from.plusHours(1)));
    }

    @Test
    @DisplayName("특정일 일정 조회 시 연속일 반복 일정이 조회일에 걸치면 해당 발생분을 반환한다")
    void findDailyListReturnsMultiDayRepeatOccurrenceWhenItOverlapsTargetDay() {
        // Given
        Long requesterId = 1L;
        Long requesteeId = 2L;
        MyRoommate myRoommate = myRoommate(10L, requesterId, requesteeId);
        LocalDateTime from = LocalDateTime.of(2026, 7, 13, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 7, 14, 0, 0);
        DailyCalendarRow repeatCalendar = dailyCalendarRow(
                200L,
                "여행",
                LocalDateTime.of(2026, 7, 5, 14, 0),
                LocalDateTime.of(2026, 7, 7, 16, 0),
                22L,
                "기타",
                null,
                300L,
                LocalDateTime.of(2026, 7, 26, 16, 0),
                RepeatType.WEEKLY
        );
        given(roommateCalendarRepository.findDailyCalendarList(myRoommate.getId(), from, to))
                .willReturn(List.of(repeatCalendar));
        given(roommateCalendarMemberRepository.findDailyCalendarMembers(List.of(200L)))
                .willReturn(List.of(new DailyCalendarMemberRow(200L, requesteeId)));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L))).willReturn(List.of());

        // When
        MyRoommateDailyCalendarListDto.Response response = calendarService.findDailyList(myRoommate, 2026, 7, 13);

        // Then
        assertThat(response.getTargetDay()).isEqualTo(LocalDateTime.of(2026, 7, 13, 0, 0).toLocalDate());
        assertThat(response.getCalendars()).hasSize(1);
        assertThat(response.getCalendars().getFirst().getCalendarBasicInfo().getStartDate()).isEqualTo(LocalDateTime.of(2026, 7, 12, 14, 0));
        assertThat(response.getCalendars().getFirst().getCalendarBasicInfo().getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 14, 16, 0));
        assertThat(response.getCalendars().getFirst().getCalendarBasicInfo().getRepeatType()).isEqualTo(RepeatType.WEEKLY);
    }

    @Test
    @DisplayName("2주 미리보기는 연도를 넘어도 기간 전체를 한 번에 조회하고 제외된 회차는 표시하지 않는다")
    void calendarDaysSpanYearBoundaryAndSkipExcludedOccurrences() {
        LocalDate start = LocalDate.of(2026, 12, 27);
        LocalDateTime from = start.atStartOfDay();
        LocalDateTime to = from.plusWeeks(2);
        LocalDateTime weekly = from.plusDays(6);
        given(roommateCalendarRepository.findMonthlyCalendarList(10L, from, to))
                .willReturn(List.of(
                        monthlyCalendarRow(100L, from.minusHours(1), from.plusHours(1), "#0000FF", null, null, null),
                        monthlyCalendarRow(101L, weekly, weekly, "#FF0000", 300L, null, RepeatType.WEEKLY)
                ));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L)))
                .willReturn(List.of(new RepeatCalendarExcludeRow(300L, weekly)));

        var days = calendarService.findCalendarDays(10L, start, start.plusWeeks(2));

        assertThat(days).extracting(MyRoommateMonthlyCalendarListDto.CalendarDay::getTargetDate)
                .containsExactlyElementsOf(start.datesUntil(start.plusWeeks(2)).toList());
        assertThat(days).filteredOn(MyRoommateMonthlyCalendarListDto.CalendarDay::getExists)
                .extracting(MyRoommateMonthlyCalendarListDto.CalendarDay::getTargetDate,
                        MyRoommateMonthlyCalendarListDto.CalendarDay::getColors)
                .containsExactly(
                        tuple(start, List.of("#0000FF")),
                        tuple(LocalDate.of(2027, 1, 9), List.of("#FF0000"))
                );
        verify(roommateCalendarRepository).findMonthlyCalendarList(10L, from, to);
        verifyNoInteractions(roommateCalendarMemberRepository, memberRepository);
    }

    @Test
    @DisplayName("월별 조회는 일반 일정과 반복 일정이 걸치는 날짜에 색상을 표시하고 제외된 회차는 건너뛴다")
    void findMyMonthlyListReturnsColorsForBasicAndRepeatCalendars() {
        // Given
        Long requesterId = 1L;
        Long requesteeId = 2L;
        MyRoommate myRoommate = myRoommate(10L, requesterId, requesteeId);
        LocalDateTime from = LocalDateTime.of(2026, 7, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 8, 1, 0, 0);
        MonthlyCalendarRow multiDayCalendar = monthlyCalendarRow(
                100L,
                LocalDateTime.of(2026, 6, 30, 12, 0),
                LocalDateTime.of(2026, 7, 2, 12, 0),
                "#FF0000",
                null,
                null,
                null
        );
        MonthlyCalendarRow basicCalendar = monthlyCalendarRow(
                101L,
                LocalDateTime.of(2026, 7, 10, 9, 0),
                LocalDateTime.of(2026, 7, 10, 10, 0),
                null,
                null,
                null,
                null
        );
        MonthlyCalendarRow repeatCalendar = monthlyCalendarRow(
                200L,
                LocalDateTime.of(2026, 7, 5, 14, 0),
                LocalDateTime.of(2026, 7, 7, 0, 0),
                "#0000FF",
                300L,
                LocalDateTime.of(2026, 7, 19, 14, 0),
                RepeatType.WEEKLY
        );
        given(roommateCalendarRepository.findMonthlyCalendarList(myRoommate.getId(), from, to))
                .willReturn(List.of(multiDayCalendar, basicCalendar, repeatCalendar));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L)))
                .willReturn(List.of(new RepeatCalendarExcludeRow(300L, LocalDateTime.of(2026, 7, 12, 14, 0))));

        // When
        MyRoommateMonthlyCalendarListDto.Response response = calendarService.findMyMonthlyList(myRoommate, 2026, 7);

        // Then
        assertThat(response.getTargetMonth()).isEqualTo(YearMonth.of(2026, 7));
        assertThat(response.getCalendarDays()).hasSize(31);
        assertThat(response.getCalendarDays())
                .filteredOn(MyRoommateMonthlyCalendarListDto.CalendarDay::getExists)
                .extracting(MyRoommateMonthlyCalendarListDto.CalendarDay::getTargetDate,
                        MyRoommateMonthlyCalendarListDto.CalendarDay::getColors)
                .containsExactly(
                        tuple(LocalDate.of(2026, 7, 1), List.of("#FF0000")),
                        tuple(LocalDate.of(2026, 7, 2), List.of("#FF0000")),
                        tuple(LocalDate.of(2026, 7, 5), List.of("#0000FF")),
                        tuple(LocalDate.of(2026, 7, 6), List.of("#0000FF")),
                        tuple(LocalDate.of(2026, 7, 10), List.of()),
                        tuple(LocalDate.of(2026, 7, 19), List.of("#0000FF")),
                        tuple(LocalDate.of(2026, 7, 20), List.of("#0000FF"))
                );
        assertThat(response.getCalendarDays())
                .filteredOn(day -> !day.getExists())
                .allSatisfy(day -> assertThat(day.getColors()).isEmpty());
        verify(excludeRoommateCalendarRepository).findRepeatCalendarExcludes(List.of(300L));
        verify(roommateCalendarMemberRepository, never()).findDailyCalendarMembers(any());
    }

    @Test
    @DisplayName("같은 날 일반 일정과 반복 일정의 색상을 조회 순서대로 중복 없이 표시한다")
    void findMyMonthlyListCollectsDistinctColorsPerDay() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L);
        LocalDateTime from = LocalDate.of(2026, 7, 1).atStartOfDay();
        LocalDateTime start = from.plusHours(9);
        LocalDateTime previous = start.minusWeeks(2);
        given(roommateCalendarRepository.findMonthlyCalendarList(myRoommate.getId(), from, from.plusMonths(1)))
                .willReturn(List.of(
                        monthlyCalendarRow(100L, previous, previous.plusHours(1), "#FF0000", 300L, null, RepeatType.BI_WEEKLY),
                        monthlyCalendarRow(101L, start, start.plusHours(1), "#0000FF", null, null, null),
                        monthlyCalendarRow(102L, start, start.plusHours(2), "#FF0000", null, null, null)
                ));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L)))
                .willReturn(List.of(new RepeatCalendarExcludeRow(300L, start.plusWeeks(2))));

        MyRoommateMonthlyCalendarListDto.Response response = calendarService.findMyMonthlyList(myRoommate, 2026, 7);

        assertThat(response.getCalendarDays())
                .filteredOn(MyRoommateMonthlyCalendarListDto.CalendarDay::getExists)
                .extracting(MyRoommateMonthlyCalendarListDto.CalendarDay::getTargetDate,
                        MyRoommateMonthlyCalendarListDto.CalendarDay::getColors)
                .containsExactly(
                        tuple(LocalDate.of(2026, 7, 1), List.of("#FF0000", "#0000FF")),
                        tuple(LocalDate.of(2026, 7, 29), List.of("#FF0000"))
                );
    }

    @Test
    @DisplayName("매월 31일 일정은 같은 시각에 시작해도 반복 ID별로 제외일과 종료일을 적용한다")
    void findMyMonthlyListAppliesExclusionsAndRepeatEndPerSeries() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L);
        LocalDateTime start = LocalDateTime.of(2026, 1, 31, 9, 0);
        LocalDateTime march = start.plusMonths(2);
        LocalDateTime may = start.plusMonths(4);
        LocalDateTime marchStart = LocalDate.of(2026, 3, 1).atStartOfDay();
        LocalDateTime mayStart = LocalDate.of(2026, 5, 1).atStartOfDay();
        List<MonthlyCalendarRow> rows = List.of(
                monthlyCalendarRow(1L, start, start.plusHours(1), "#FF0000", 10L, may, RepeatType.MONTHLY),
                monthlyCalendarRow(2L, start, start.plusHours(1), "#0000FF", 20L, march, RepeatType.MONTHLY)
        );
        given(roommateCalendarRepository.findMonthlyCalendarList(myRoommate.getId(), marchStart, marchStart.plusMonths(1)))
                .willReturn(rows);
        given(roommateCalendarRepository.findMonthlyCalendarList(myRoommate.getId(), mayStart, mayStart.plusMonths(1)))
                .willReturn(rows);
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(10L, 20L)))
                .willReturn(List.of(new RepeatCalendarExcludeRow(10L, march)));

        var marchResponse = calendarService.findMyMonthlyList(myRoommate, 2026, 3);
        var mayResponse = calendarService.findMyMonthlyList(myRoommate, 2026, 5);

        assertThat(marchResponse.getCalendarDays())
                .filteredOn(MyRoommateMonthlyCalendarListDto.CalendarDay::getExists)
                .extracting(MyRoommateMonthlyCalendarListDto.CalendarDay::getTargetDate,
                        MyRoommateMonthlyCalendarListDto.CalendarDay::getColors)
                .containsExactly(tuple(march.toLocalDate(), List.of("#0000FF")));
        assertThat(mayResponse.getCalendarDays())
                .filteredOn(MyRoommateMonthlyCalendarListDto.CalendarDay::getExists)
                .extracting(MyRoommateMonthlyCalendarListDto.CalendarDay::getTargetDate,
                        MyRoommateMonthlyCalendarListDto.CalendarDay::getColors)
                .containsExactly(tuple(may.toLocalDate(), List.of("#FF0000")));
    }

    @Test
    @DisplayName("월별 조회는 하루 종일 일정을 표시하고 매월 반복일이 없는 달은 건너뛴다")
    void findMyMonthlyListIncludesAllDayCalendarsAndSkipsMissingDaysOfMonth() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L);
        LocalDateTime from = LocalDate.of(2028, 2, 1).atStartOfDay();
        LocalDateTime january29 = from.minusDays(3);
        LocalDateTime january31 = from.minusDays(1);
        given(roommateCalendarRepository.findMonthlyCalendarList(myRoommate.getId(), from, from.plusMonths(1)))
                .willReturn(List.of(
                        monthlyCalendarRow(100L, january29, january29, "#0000FF", 300L, null, RepeatType.MONTHLY),
                        monthlyCalendarRow(101L, january31, january31, "#FF0000", 301L, null, RepeatType.MONTHLY),
                        monthlyCalendarRow(102L, from, from, "#FFFFFF", null, null, null)
                ));
        given(excludeRoommateCalendarRepository.findRepeatCalendarExcludes(List.of(300L, 301L)))
                .willReturn(List.of());

        MyRoommateMonthlyCalendarListDto.Response response = calendarService.findMyMonthlyList(myRoommate, 2028, 2);

        assertThat(response.getCalendarDays()).hasSize(29);
        assertThat(response.getCalendarDays())
                .filteredOn(MyRoommateMonthlyCalendarListDto.CalendarDay::getExists)
                .extracting(MyRoommateMonthlyCalendarListDto.CalendarDay::getTargetDate,
                        MyRoommateMonthlyCalendarListDto.CalendarDay::getColors)
                .containsExactly(
                        tuple(LocalDate.of(2028, 2, 1), List.of("#FFFFFF")),
                        tuple(LocalDate.of(2028, 2, 29), List.of("#0000FF"))
                );
    }

    @Test
    @DisplayName("작성자가 일반 일정을 수정하면 일정 내용과 카테고리를 변경하고 새 담당자를 추가한다")
    void modifyCalendarUpdatesCalendarCategoryAndAddsMembersWhenOwnerRequests() {
        // Given
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long newMemberId = 2L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, newMemberId);
        RoommateCalendar calendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "생활",
                "기존 제목",
                "기존 내용",
                LocalDateTime.of(2026, 7, 4, 9, 0),
                LocalDateTime.of(2026, 7, 4, 10, 0)
        );
        CalendarDto.Request request = calendarRequest(
                "수정 제목",
                "수정 내용",
                LocalDateTime.of(2026, 7, 5, 11, 0),
                LocalDateTime.of(2026, 7, 5, 12, 0),
                30L,
                List.of(ownerId, newMemberId)
        );

        stubCategory(myRoommate, 30L, "청소");
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(calendar));
        given(roommateCalendarMemberRepository.findByRoommateCalendar(calendar))
                .willReturn(List.of(RoommateCalendarMember.of(calendar, ownerId)));

        // When
        CalendarDto.Response response = calendarService.modifyCalendar(ownerId, calendarId, request);

        // Then
        assertThat(calendar.getTitle()).isEqualTo("수정 제목");
        assertThat(calendar.getContents()).isEqualTo("수정 내용");
        assertThat(calendar.getStartDate()).isEqualTo(LocalDateTime.of(2026, 7, 5, 11, 0));
        assertThat(calendar.getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 5, 12, 0));
        assertThat(calendar.getRoommateCalendarCategory().getName()).isEqualTo("청소");
        assertThat(response.getUpdatedAt()).isNotNull();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<RoommateCalendarMember>> membersCaptor = ArgumentCaptor.forClass(List.class);
        verify(roommateCalendarMemberRepository).saveAll(membersCaptor.capture());
        assertThat(membersCaptor.getValue())
                .extracting(RoommateCalendarMember::getMemberId)
                .containsExactly(newMemberId);
        assertThat(membersCaptor.getValue())
                .extracting(member -> member.getRoommateCalendar().getId())
                .containsExactly(calendarId);
        verify(roommateCalendarMemberRepository, never()).deleteById(any(RoommateCalendarMemberId.class));
    }

    @Test
    @DisplayName("작성자가 일반 일정 담당자를 제외하면 기존 담당자 연결을 삭제한다")
    void modifyCalendarDeletesRemovedMembersWhenOwnerRequests() {
        // Given
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long removedMemberId = 2L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, removedMemberId);
        RoommateCalendar calendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "생활",
                "기존 제목",
                "기존 내용",
                LocalDateTime.of(2026, 7, 4, 9, 0),
                LocalDateTime.of(2026, 7, 4, 10, 0)
        );
        CalendarDto.Request request = calendarRequest(
                "수정 제목",
                "수정 내용",
                LocalDateTime.of(2026, 7, 5, 11, 0),
                LocalDateTime.of(2026, 7, 5, 12, 0),
                30L,
                List.of(ownerId)
        );

        stubCategory(myRoommate, 30L, "청소");
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(calendar));
        given(roommateCalendarMemberRepository.findByRoommateCalendar(calendar))
                .willReturn(List.of(
                        RoommateCalendarMember.of(calendar, ownerId),
                        RoommateCalendarMember.of(calendar, removedMemberId)
                ));

        // When
        CalendarDto.Response response = calendarService.modifyCalendar(ownerId, calendarId, request);

        // Then
        assertThat(response.getUpdatedAt()).isNotNull();
        verify(roommateCalendarMemberRepository).saveAll(List.of());

        ArgumentCaptor<RoommateCalendarMemberId> idCaptor = ArgumentCaptor.forClass(RoommateCalendarMemberId.class);
        verify(roommateCalendarMemberRepository).deleteById(idCaptor.capture());
        assertThat(idCaptor.getValue().getRoommateCalendarId()).isEqualTo(calendarId);
        assertThat(idCaptor.getValue().getMemberId()).isEqualTo(removedMemberId);
    }

    @Test
    @DisplayName("일반 일정 수정 시 캘린더가 없으면 캘린더 없음 예외를 던지고 수정하지 않는다")
    void modifyCalendarThrowsWhenCalendarDoesNotExist() {
        // Given
        Long memberId = 1L;
        Long calendarId = 100L;
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> calendarService.modifyCalendar(memberId, calendarId, calendarRequest(
                "수정 제목",
                "수정 내용",
                LocalDateTime.of(2026, 7, 5, 11, 0),
                LocalDateTime.of(2026, 7, 5, 12, 0),
                30L,
                List.of(memberId)
        )))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_NOT_FOUND));
        verifyNoInteractions(memberRepository, roommateCalendarMemberRepository);
    }

    @Test
    @DisplayName("일반 일정 수정 시 작성자가 아니면 접근 거부 예외를 던지고 수정하지 않는다")
    void modifyCalendarThrowsWhenMemberIsNotOwner() {
        // Given
        Long ownerId = 1L;
        Long requesterId = 2L;
        Long calendarId = 100L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, requesterId);
        RoommateCalendar calendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "생활",
                "기존 제목",
                "기존 내용",
                LocalDateTime.of(2026, 7, 4, 9, 0),
                LocalDateTime.of(2026, 7, 4, 10, 0)
        );

        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(calendar));

        // When & Then
        assertThatThrownBy(() -> calendarService.modifyCalendar(requesterId, calendarId, calendarRequest(
                "수정 제목",
                "수정 내용",
                LocalDateTime.of(2026, 7, 5, 11, 0),
                LocalDateTime.of(2026, 7, 5, 12, 0),
                30L,
                List.of(ownerId, requesterId)
        )))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_ACCESS_DENIED));
        assertThat(calendar.getTitle()).isEqualTo("기존 제목");
        assertThat(calendar.getRoommateCalendarCategory().getName()).isEqualTo("생활");
        verifyNoInteractions(memberRepository, roommateCalendarMemberRepository);
    }

    @Test
    @DisplayName("일반 일정 수정 시 룸메이트 구성원이 아닌 담당자가 포함되면 접근 거부 예외를 던지고 담당자를 변경하지 않는다")
    void modifyCalendarThrowsWhenMemberIdsContainNonRoommateMember() {
        // Given
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long roommateMemberId = 2L;
        Long nonRoommateMemberId = 999L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, roommateMemberId);
        RoommateCalendar calendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "생활",
                "기존 제목",
                "기존 내용",
                LocalDateTime.of(2026, 7, 4, 9, 0),
                LocalDateTime.of(2026, 7, 4, 10, 0)
        );

        stubCategory(myRoommate, 30L, "청소");
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(calendar));

        // When & Then
        assertThatThrownBy(() -> calendarService.modifyCalendar(ownerId, calendarId, calendarRequest(
                "수정 제목",
                "수정 내용",
                LocalDateTime.of(2026, 7, 5, 11, 0),
                LocalDateTime.of(2026, 7, 5, 12, 0),
                30L,
                List.of(ownerId, nonRoommateMemberId)
        )))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_ACCESS_DENIED));
        verify(roommateCalendarMemberRepository, never()).findByRoommateCalendar(any(RoommateCalendar.class));
        verify(roommateCalendarMemberRepository, never()).saveAll(any());
        verify(roommateCalendarMemberRepository, never()).deleteById(any(RoommateCalendarMemberId.class));
    }

    @Test
    @DisplayName("작성자가 일정을 삭제하면 캘린더를 삭제 상태로 변경하고 수정 시간을 반환한다")
    void deleteCalendarSoftDeletesWhenOwnerRequests() {
        // Given
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long roommateMemberId = 2L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, roommateMemberId);
        RoommateCalendar calendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "생활",
                "삭제할 일정",
                "삭제할 내용",
                LocalDateTime.of(2026, 7, 4, 9, 0),
                LocalDateTime.of(2026, 7, 4, 10, 0)
        );

        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(calendar));

        // When
        CalendarDto.Response response = calendarService.delete(ownerId, calendarId);

        // Then
        assertThat(calendar.getIsDeleted()).isTrue();
        assertThat(response.getUpdatedAt()).isNotNull();
        verifyNoInteractions(memberRepository, roommateCalendarMemberRepository, repeatRoommateCalendarRepository, excludeRoommateCalendarRepository);
    }

    @Test
    @DisplayName("일정 삭제 시 캘린더가 없으면 캘린더 없음 예외를 던지고 삭제하지 않는다")
    void deleteCalendarThrowsWhenDoesNotExist() {
        // Given
        Long memberId = 1L;
        Long calendarId = 100L;
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> calendarService.delete(memberId, calendarId))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_NOT_FOUND));
        verifyNoInteractions(memberRepository, roommateCalendarMemberRepository, repeatRoommateCalendarRepository, excludeRoommateCalendarRepository);
    }

    @Test
    @DisplayName("일정 삭제 시 작성자가 아니면 접근 거부 예외를 던지고 삭제하지 않는다")
    void deleteThrowsWhenMemberIsNotOwner() {
        // Given
        Long ownerId = 1L;
        Long requesterId = 2L;
        Long calendarId = 100L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, requesterId);
        RoommateCalendar calendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "생활",
                "삭제할 일정",
                "삭제할 내용",
                LocalDateTime.of(2026, 7, 4, 9, 0),
                LocalDateTime.of(2026, 7, 4, 10, 0)
        );

        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(calendar));

        // When & Then
        assertThatThrownBy(() -> calendarService.delete(requesterId, calendarId))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_ACCESS_DENIED));
        assertThat(calendar.getIsDeleted()).isFalse();
        verifyNoInteractions(memberRepository, roommateCalendarMemberRepository, repeatRoommateCalendarRepository, excludeRoommateCalendarRepository);
    }

    @Test
    @DisplayName("반복 일정 중 하나만 수정하면 원래 반복 일자를 제외하고 요청 일정으로 단일 일정을 저장한다")
    void modifyRepeatCalendarThisSavesSingleAndExcludesOriginalOccurrence() {
        // Given
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long roommateMemberId = 2L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, roommateMemberId);
        RoommateCalendar masterCalendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "청소",
                "기존 반복",
                "기존 내용",
                LocalDateTime.of(2026, 7, 5, 16, 0),
                LocalDateTime.of(2026, 7, 5, 18, 0)
        );
        RepeatRoommateCalendar repeatCalendar = repeatRoommateCalendar(
                500L,
                masterCalendar,
                LocalDateTime.of(2026, 8, 31, 18, 0),
                RepeatType.WEEKLY
        );
        RepeatCalendarModifyDto.Request request = repeatModifyRequest(
                RepeatCalendarModifyType.THIS,
                "수정 반복",
                "수정 내용",
                LocalDateTime.of(2026, 7, 11, 12, 0),
                LocalDateTime.of(2026, 7, 13, 20, 0),
                30L,
                LocalDateTime.of(2026, 9, 30, 20, 0),
                RepeatType.BI_WEEKLY,
                List.of(ownerId, roommateMemberId),
                LocalDateTime.of(2026, 7, 12, 16, 0),
                LocalDateTime.of(2026, 7, 12, 18, 0)
        );

        stubCategory(myRoommate, 30L, "공과금");
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(masterCalendar));
        given(repeatRoommateCalendarRepository.findOneByRoommateCalendar(masterCalendar)).willReturn(Optional.of(repeatCalendar));
        given(roommateCalendarRepository.save(any(RoommateCalendar.class)))
                .willAnswer(invocation -> savedCalendar(300L, invocation.getArgument(0)));

        // When
        RepeatCalendarModifyDto.Response response = calendarService.modifyRepeat(ownerId, calendarId, myRoommate, request);

        // Then
        ArgumentCaptor<RoommateCalendar> calendarCaptor = ArgumentCaptor.forClass(RoommateCalendar.class);
        verify(roommateCalendarRepository).save(calendarCaptor.capture());
        assertThat(calendarCaptor.getValue().getTitle()).isEqualTo("수정 반복");
        assertThat(calendarCaptor.getValue().getStartDate()).isEqualTo(LocalDateTime.of(2026, 7, 11, 12, 0));
        assertThat(calendarCaptor.getValue().getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 13, 20, 0));

        ArgumentCaptor<ExcludeRoommateCalendar> excludeCaptor = ArgumentCaptor.forClass(ExcludeRoommateCalendar.class);
        verify(excludeRoommateCalendarRepository).save(excludeCaptor.capture());
        assertThat(excludeCaptor.getValue().getRepeatRoommateCalendar()).isSameAs(repeatCalendar);
        assertThat(excludeCaptor.getValue().getExcludeAt()).isEqualTo(LocalDateTime.of(2026, 7, 12, 16, 0));
        assertThat(repeatCalendar.getEndDate()).isEqualTo(LocalDateTime.of(2026, 8, 31, 18, 0));
        assertThat(repeatCalendar.getRepeatType()).isEqualTo(RepeatType.WEEKLY);
        assertThat(response.getUpdatedAt()).isNotNull();
        verify(repeatRoommateCalendarRepository, never()).save(any(RepeatRoommateCalendar.class));
    }

    @Test
    @DisplayName("반복 회차 수정에서 반복 주기에 없는 원래 날짜를 거부한다")
    void modifyRepeatCalendarRejectsDateOutsideRepeatPattern() {
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long roommateMemberId = 2L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, roommateMemberId);
        RoommateCalendar masterCalendar = roommateCalendar(
                calendarId, myRoommate, ownerId, "청소", "기존 반복", "기존 내용",
                LocalDateTime.of(2026, 7, 5, 16, 0), LocalDateTime.of(2026, 7, 5, 18, 0));
        RepeatRoommateCalendar repeatCalendar = repeatRoommateCalendar(
                500L, masterCalendar, null, RepeatType.WEEKLY);
        RepeatCalendarModifyDto.Request request = repeatModifyRequest(
                RepeatCalendarModifyType.THIS, "수정", "내용",
                LocalDateTime.of(2026, 7, 11, 12, 0), LocalDateTime.of(2026, 7, 11, 13, 0),
                30L, null, RepeatType.WEEKLY, List.of(ownerId),
                LocalDateTime.of(2026, 7, 13, 16, 0), LocalDateTime.of(2026, 7, 13, 18, 0));

        stubCategory(myRoommate, 30L, "공과금");
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(masterCalendar));
        given(repeatRoommateCalendarRepository.findOneByRoommateCalendar(masterCalendar)).willReturn(Optional.of(repeatCalendar));

        assertThatThrownBy(() -> calendarService.modifyRepeat(ownerId, calendarId, myRoommate, request))
                .isInstanceOf(BusinessException.class);
        verify(roommateCalendarRepository, never()).save(any(RoommateCalendar.class));
        verify(excludeRoommateCalendarRepository, never()).save(any(ExcludeRoommateCalendar.class));
    }

    @Test
    @DisplayName("반복 일정 중 선택 일자부터 수정하면 기존 반복을 직전까지 끊고 요청 일정으로 새 반복을 저장한다")
    void modifyRepeatCalendarThisAndFollowingSplitsRepeat() {
        // Given
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long roommateMemberId = 2L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, roommateMemberId);
        RoommateCalendar masterCalendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "청소",
                "기존 반복",
                "기존 내용",
                LocalDateTime.of(2026, 7, 5, 16, 0),
                LocalDateTime.of(2026, 7, 5, 18, 0)
        );
        RepeatRoommateCalendar repeatCalendar = repeatRoommateCalendar(
                500L,
                masterCalendar,
                LocalDateTime.of(2026, 8, 31, 18, 0),
                RepeatType.WEEKLY
        );
        RepeatCalendarModifyDto.Request request = repeatModifyRequest(
                RepeatCalendarModifyType.THIS_AND_FOLLOWING,
                "수정 반복",
                "수정 내용",
                LocalDateTime.of(2026, 7, 11, 12, 0),
                LocalDateTime.of(2026, 7, 13, 20, 0),
                30L,
                LocalDateTime.of(2026, 9, 30, 20, 0),
                RepeatType.BI_WEEKLY,
                List.of(ownerId, roommateMemberId),
                LocalDateTime.of(2026, 7, 12, 16, 0),
                LocalDateTime.of(2026, 7, 12, 18, 0)
        );

        stubCategory(myRoommate, 30L, "공과금");
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(masterCalendar));
        given(repeatRoommateCalendarRepository.findOneByRoommateCalendar(masterCalendar)).willReturn(Optional.of(repeatCalendar));
        given(roommateCalendarRepository.save(any(RoommateCalendar.class)))
                .willAnswer(invocation -> savedCalendar(300L, invocation.getArgument(0)));

        // When
        RepeatCalendarModifyDto.Response response = calendarService.modifyRepeat(ownerId, calendarId, myRoommate, request);

        // Then
        assertThat(repeatCalendar.getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 5, 18, 0));
        assertThat(repeatCalendar.getRepeatType()).isEqualTo(RepeatType.WEEKLY);

        ArgumentCaptor<RoommateCalendar> calendarCaptor = ArgumentCaptor.forClass(RoommateCalendar.class);
        verify(roommateCalendarRepository).save(calendarCaptor.capture());
        assertThat(calendarCaptor.getValue().getStartDate()).isEqualTo(LocalDateTime.of(2026, 7, 11, 12, 0));
        assertThat(calendarCaptor.getValue().getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 13, 20, 0));

        ArgumentCaptor<RepeatRoommateCalendar> repeatCaptor = ArgumentCaptor.forClass(RepeatRoommateCalendar.class);
        verify(repeatRoommateCalendarRepository).save(repeatCaptor.capture());
        assertThat(repeatCaptor.getValue().getRoommateCalendar().getId()).isEqualTo(300L);
        assertThat(repeatCaptor.getValue().getEndDate()).isEqualTo(LocalDateTime.of(2026, 9, 30, 20, 0));
        assertThat(repeatCaptor.getValue().getRepeatType()).isEqualTo(RepeatType.BI_WEEKLY);
        assertThat(response.getUpdatedAt()).isNotNull();
        verify(excludeRoommateCalendarRepository, never()).save(any(ExcludeRoommateCalendar.class));
    }

    @Test
    @DisplayName("격주 반복 일정 중 선택 일자부터 수정하면 기존 반복을 직전 격주 일정 종료일까지 끊는다")
    void modifyRepeatCalendarThisAndFollowingEndsBiWeeklyRepeatAtPreviousOccurrenceEnd() {
        // Given
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long roommateMemberId = 2L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, roommateMemberId);
        RoommateCalendar masterCalendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "청소",
                "기존 반복",
                "기존 내용",
                LocalDateTime.of(2026, 7, 5, 16, 0),
                LocalDateTime.of(2026, 7, 5, 18, 0)
        );
        RepeatRoommateCalendar repeatCalendar = repeatRoommateCalendar(
                500L,
                masterCalendar,
                LocalDateTime.of(2026, 8, 31, 18, 0),
                RepeatType.BI_WEEKLY
        );
        RepeatCalendarModifyDto.Request request = repeatModifyRequest(
                RepeatCalendarModifyType.THIS_AND_FOLLOWING,
                "수정 반복",
                "수정 내용",
                LocalDateTime.of(2026, 7, 19, 12, 0),
                LocalDateTime.of(2026, 7, 19, 20, 0),
                30L,
                LocalDateTime.of(2026, 9, 30, 20, 0),
                RepeatType.WEEKLY,
                List.of(ownerId, roommateMemberId),
                LocalDateTime.of(2026, 7, 19, 16, 0),
                LocalDateTime.of(2026, 7, 19, 18, 0)
        );

        stubCategory(myRoommate, 30L, "공과금");
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(masterCalendar));
        given(repeatRoommateCalendarRepository.findOneByRoommateCalendar(masterCalendar)).willReturn(Optional.of(repeatCalendar));
        given(roommateCalendarRepository.save(any(RoommateCalendar.class)))
                .willAnswer(invocation -> savedCalendar(300L, invocation.getArgument(0)));

        // When
        calendarService.modifyRepeat(ownerId, calendarId, myRoommate, request);

        // Then
        assertThat(repeatCalendar.getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 5, 18, 0));
        assertThat(repeatCalendar.getRepeatType()).isEqualTo(RepeatType.BI_WEEKLY);
    }

    @Test
    @DisplayName("월간 반복 일정 중 선택 일자부터 수정하면 기존 반복을 직전 월간 일정 종료일까지 끊는다")
    void modifyRepeatCalendarThisAndFollowingEndsMonthlyRepeatAtPreviousOccurrenceEnd() {
        // Given
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long roommateMemberId = 2L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, roommateMemberId);
        RoommateCalendar masterCalendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "청소",
                "기존 반복",
                "기존 내용",
                LocalDateTime.of(2026, 7, 31, 16, 0),
                LocalDateTime.of(2026, 7, 31, 18, 0)
        );
        RepeatRoommateCalendar repeatCalendar = repeatRoommateCalendar(
                500L,
                masterCalendar,
                LocalDateTime.of(2026, 12, 31, 18, 0),
                RepeatType.MONTHLY
        );
        RepeatCalendarModifyDto.Request request = repeatModifyRequest(
                RepeatCalendarModifyType.THIS_AND_FOLLOWING,
                "수정 반복",
                "수정 내용",
                LocalDateTime.of(2026, 8, 31, 12, 0),
                LocalDateTime.of(2026, 8, 31, 20, 0),
                30L,
                LocalDateTime.of(2026, 12, 31, 20, 0),
                RepeatType.MONTHLY,
                List.of(ownerId, roommateMemberId),
                LocalDateTime.of(2026, 8, 31, 16, 0),
                LocalDateTime.of(2026, 8, 31, 18, 0)
        );

        stubCategory(myRoommate, 30L, "공과금");
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(masterCalendar));
        given(repeatRoommateCalendarRepository.findOneByRoommateCalendar(masterCalendar)).willReturn(Optional.of(repeatCalendar));
        given(roommateCalendarRepository.save(any(RoommateCalendar.class)))
                .willAnswer(invocation -> savedCalendar(300L, invocation.getArgument(0)));

        // When
        calendarService.modifyRepeat(ownerId, calendarId, myRoommate, request);

        // Then
        assertThat(repeatCalendar.getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 31, 18, 0));
        assertThat(repeatCalendar.getRepeatType()).isEqualTo(RepeatType.MONTHLY);
    }

    @Test
    @DisplayName("전체 수정에서 반복 주기를 바꾸면 선택 회차를 포함하는 기준일과 요청 기간을 저장한다")
    void modifyRepeatCalendarAllAlignsNewCadenceToSelectedOccurrence() {
        // Given
        Long calendarId = 100L;
        Long ownerId = 1L;
        Long roommateMemberId = 2L;
        MyRoommate myRoommate = myRoommate(10L, ownerId, roommateMemberId);
        RoommateCalendar masterCalendar = roommateCalendar(
                calendarId,
                myRoommate,
                ownerId,
                "청소",
                "기존 반복",
                "기존 내용",
                LocalDateTime.of(2026, 7, 5, 16, 0),
                LocalDateTime.of(2026, 7, 5, 18, 0)
        );
        RepeatRoommateCalendar repeatCalendar = repeatRoommateCalendar(
                500L,
                masterCalendar,
                LocalDateTime.of(2026, 8, 31, 18, 0),
                RepeatType.WEEKLY
        );
        RepeatCalendarModifyDto.Request request = repeatModifyRequest(
                RepeatCalendarModifyType.ALL,
                "수정 반복",
                "수정 내용",
                LocalDateTime.of(2026, 7, 11, 12, 0),
                LocalDateTime.of(2026, 7, 13, 20, 0),
                30L,
                LocalDateTime.of(2026, 9, 30, 20, 0),
                RepeatType.BI_WEEKLY,
                List.of(ownerId, roommateMemberId),
                LocalDateTime.of(2026, 7, 12, 16, 0),
                LocalDateTime.of(2026, 7, 12, 18, 0)
        );

        stubCategory(myRoommate, 30L, "공과금");
        given(roommateCalendarRepository.findActiveByIdForUpdate(calendarId)).willReturn(Optional.of(masterCalendar));
        given(repeatRoommateCalendarRepository.findOneByRoommateCalendar(masterCalendar)).willReturn(Optional.of(repeatCalendar));
        given(roommateCalendarMemberRepository.findByRoommateCalendar(masterCalendar))
                .willReturn(List.of(RoommateCalendarMember.of(masterCalendar, ownerId)));

        // When
        RepeatCalendarModifyDto.Response response = calendarService.modifyRepeat(ownerId, calendarId, myRoommate, request);

        // Then
        assertThat(masterCalendar.getTitle()).isEqualTo("수정 반복");
        assertThat(masterCalendar.getContents()).isEqualTo("수정 내용");
        assertThat(masterCalendar.getStartDate()).isEqualTo(LocalDateTime.of(2026, 7, 11, 12, 0));
        assertThat(masterCalendar.getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 13, 20, 0));
        assertThat(masterCalendar.getRoommateCalendarCategory().getName()).isEqualTo("공과금");
        assertThat(repeatCalendar.getEndDate()).isEqualTo(LocalDateTime.of(2026, 9, 30, 20, 0));
        assertThat(repeatCalendar.getRepeatType()).isEqualTo(RepeatType.BI_WEEKLY);
        assertThat(response.getUpdatedAt()).isNotNull();
        verify(roommateCalendarRepository, never()).save(any(RoommateCalendar.class));
        verify(repeatRoommateCalendarRepository, never()).save(any(RepeatRoommateCalendar.class));
        verify(excludeRoommateCalendarRepository, never()).save(any(ExcludeRoommateCalendar.class));
    }

    private void stubCategory(MyRoommate myRoommate, Long categoryId, String name) {
        RoommateCalendarCategory category = RoommateCalendarCategory.builder().id(categoryId).name(name).build();
        given(roommateCalendarCategoryRepository.findByIdAndIsDeletedFalse(categoryId)).willReturn(Optional.of(category));
        given(categoryColors.existsByMyRoommateAndRoommateCalendarCategory(myRoommate, category)).willReturn(true);
    }

    private CalendarDto.Request calendarRequest(
            String title,
            String contents,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Long categoryId,
            List<Long> memberIds
    ) {
        CalendarDto.Request request = new CalendarDto.Request();
        request.setCalendar(calendarInfo(title, contents, startDate, endDate));
        request.setCategoryId(categoryId);
        request.setMemberIds(memberIds);
        return request;
    }

    private CalendarDto.Request calendarSaveRequest(
            CalendarDto.CalendarInfoDto calendar,
            Long categoryId,
            List<Long> memberIds
    ) {
        CalendarDto.Request request = new CalendarDto.Request();
        request.setCalendar(calendar);
        request.setCategoryId(categoryId);
        request.setMemberIds(memberIds);
        return request;
    }

    private RepeatCalendarDto.Request repeatCalendarRequest(
            String title,
            String contents,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Long categoryId,
            LocalDateTime repeatEndDate,
            RepeatType repeatType,
            List<Long> memberIds
    ) {
        RepeatCalendarDto.Request request = new RepeatCalendarDto.Request();
        request.setCalendar(calendarInfo(title, contents, startDate, endDate));
        request.setCategoryId(categoryId);
        request.setRepeatInfo(repeatCalendarInfo(repeatEndDate, repeatType));
        request.setMemberIds(memberIds);
        return request;
    }

    private RepeatCalendarModifyDto.Request repeatModifyRequest(
            RepeatCalendarModifyType modifyType,
            String title,
            String contents,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Long categoryId,
            LocalDateTime repeatEndDate,
            RepeatType repeatType,
            List<Long> memberIds,
            LocalDateTime originalStartDate,
            LocalDateTime originalEndDate
    ) {
        RepeatCalendarModifyDto.Request request = new RepeatCalendarModifyDto.Request();
        request.setModifyType(modifyType);
        request.setCalendar(calendarInfo(title, contents, startDate, endDate));
        request.setCategoryId(categoryId);
        request.setRepeatInfo(repeatCalendarInfo(repeatEndDate, repeatType));
        request.setMemberIds(memberIds);
        request.setOriginalCalendar(originalCalendar(originalStartDate, originalEndDate));
        return request;
    }

    private CalendarDto.CalendarInfoDto calendarInfo(
            String title,
            String contents,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        CalendarDto.CalendarInfoDto calendarInfo = new CalendarDto.CalendarInfoDto();
        calendarInfo.setMyRoommateId(10L);
        calendarInfo.setTitle(title);
        calendarInfo.setContents(contents);
        calendarInfo.setStartDate(startDate);
        calendarInfo.setEndDate(endDate);
        return calendarInfo;
    }

    private RepeatCalendarDto.RepeatCalendarInfo repeatCalendarInfo(LocalDateTime endDate, RepeatType repeatType) {
        RepeatCalendarDto.RepeatCalendarInfo repeatInfo = new RepeatCalendarDto.RepeatCalendarInfo();
        repeatInfo.setEndDate(endDate);
        repeatInfo.setRepeatType(repeatType);
        return repeatInfo;
    }

    private RepeatCalendarModifyDto.OriginalCalendar originalCalendar(LocalDateTime startDate, LocalDateTime endDate) {
        RepeatCalendarModifyDto.OriginalCalendar originalCalendar = new RepeatCalendarModifyDto.OriginalCalendar();
        originalCalendar.setStartDate(startDate);
        originalCalendar.setEndDate(endDate);
        return originalCalendar;
    }

    private DailyCalendarRow dailyCalendarRow(
            Long calendarId,
            String title,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Long categoryId,
            String categoryName,
            String categoryColor,
            Long repeatCalendarId,
            LocalDateTime repeatEndDate,
            RepeatType repeatType
    ) {
        return new DailyCalendarRow(
                calendarId,
                title,
                startDate,
                endDate,
                categoryId,
                categoryName,
                categoryColor,
                repeatCalendarId,
                repeatEndDate,
                repeatType,
                startDate.equals(endDate));
    }

    private MonthlyCalendarRow monthlyCalendarRow(
            Long calendarId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            String color,
            Long repeatCalendarId,
            LocalDateTime repeatEndDate,
            RepeatType repeatType
    ) {
        return new MonthlyCalendarRow(
                calendarId,
                startDate,
                endDate,
                color,
                repeatCalendarId,
                repeatEndDate,
                repeatType,
                startDate.equals(endDate));
    }

    private MyRoommate myRoommate(Long id, Long requesterId, Long requesteeId) {
        RoommateMatchingRequired matchingRequired = RoommateMatchingRequired.builder()
                .requesterId(requesterId)
                .requesteeId(requesteeId)
                .status(RoommateRequiredStatus.ACCEPTED)
                .build();

        return MyRoommate.builder()
                .id(id)
                .roommateMatchingRequired(matchingRequired)
                .isDeleted(false)
                .build();
    }

    private Member member(Long id) {
        return Member.builder().id(id).build();
    }

    private RoommateCalendar roommateCalendar(
            Long id,
            MyRoommate myRoommate,
            Long ownerId,
            String categoryName,
            String title,
            String contents,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        return RoommateCalendar.builder()
                .id(id)
                .myRoommate(myRoommate)
                .memberId(ownerId)
                .roommateCalendarCategory(RoommateCalendarCategory.builder().id(20L).name(categoryName).build())
                .title(title)
                .contents(contents)
                .startDate(startDate)
                .endDate(endDate)
                .isDeleted(false)
                .build();
    }

    private RepeatRoommateCalendar repeatRoommateCalendar(
            Long id,
            RoommateCalendar calendar,
            LocalDateTime endDate,
            RepeatType repeatType
    ) {
        return RepeatRoommateCalendar.builder()
                .id(id)
                .roommateCalendar(calendar)
                .endDate(endDate)
                .repeatType(repeatType)
                .build();
    }

    private RoommateCalendar savedCalendar(Long id, RoommateCalendar calendar) {
        return RoommateCalendar.builder()
                .id(id)
                .myRoommate(calendar.getMyRoommate())
                .memberId(calendar.getMemberId())
                .roommateCalendarCategory(calendar.getRoommateCalendarCategory())
                .title(calendar.getTitle())
                .contents(calendar.getContents())
                .startDate(calendar.getStartDate())
                .endDate(calendar.getEndDate())
                .isDeleted(calendar.getIsDeleted())
                .build();
    }
    @Test
    @DisplayName("캘린더 저장 서비스는 요청 값으로 룸메이트 캘린더를 저장한다")
    void roommateCalendarServiceSavesCalendarValues() {
        // Given
        RoommateCalendarServiceImpl service = new RoommateCalendarServiceImpl(roommateCalendarRepository);
        MyRoommate myRoommate = MyRoommate.builder().id(10L).build();
        Long ownerId = 1L;
        RoommateCalendarCategory category = RoommateCalendarCategory.builder().id(20L).name("청소").build();
        CalendarDto.CalendarInfoDto dto = new CalendarDto.CalendarInfoDto();
        dto.setTitle("거실 청소");
        dto.setContents("저녁 전까지");
        dto.setStartDate(LocalDateTime.of(2026, 7, 10, 10, 0));
        dto.setEndDate(LocalDateTime.of(2026, 7, 10, 11, 0));
        when(roommateCalendarRepository.save(any(RoommateCalendar.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        RoommateCalendar saved = service.save(myRoommate, ownerId, category, dto);

        // Then
        assertThat(saved.getMyRoommate()).isSameAs(myRoommate);
        assertThat(saved.getMemberId()).isEqualTo(ownerId);
        assertThat(saved.getRoommateCalendarCategory()).isSameAs(category);
        assertThat(saved.getTitle()).isEqualTo("거실 청소");
        assertThat(saved.getContents()).isEqualTo("저녁 전까지");
        verify(roommateCalendarRepository).save(saved);
    }

    @Test
    @DisplayName("캘린더 저장 서비스는 캘린더가 없으면 캘린더 없음 예외를 던진다")
    void roommateCalendarServiceThrowsWhenCalendarMissing() {
        // Given
        RoommateCalendarServiceImpl service = new RoommateCalendarServiceImpl(roommateCalendarRepository);
        when(roommateCalendarRepository.findById(100L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.findByIdOrThrow(100L))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_NOT_FOUND));
    }

    @Test
    @DisplayName("반복 캘린더 서비스는 반복 정보의 종료일과 반복 타입을 저장한다")
    void repeatRoommateCalendarServiceSavesRepeatInfo() {
        // Given
        RepeatRoommateCalendarServiceImpl service = new RepeatRoommateCalendarServiceImpl(repeatRoommateCalendarRepository);
        RoommateCalendar calendar = RoommateCalendar.builder().id(100L).build();
        RepeatCalendarDto.RepeatCalendarInfo repeatInfo = new RepeatCalendarDto.RepeatCalendarInfo();
        repeatInfo.setEndDate(LocalDateTime.of(2026, 8, 1, 10, 0));
        repeatInfo.setRepeatType(RepeatType.WEEKLY);
        when(repeatRoommateCalendarRepository.save(any(RepeatRoommateCalendar.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        RepeatRoommateCalendar saved = service.save(calendar, repeatInfo);

        // Then
        assertThat(saved.getRoommateCalendar()).isSameAs(calendar);
        assertThat(saved.getEndDate()).isEqualTo(LocalDateTime.of(2026, 8, 1, 10, 0));
        assertThat(saved.getRepeatType()).isEqualTo(RepeatType.WEEKLY);
    }

}
