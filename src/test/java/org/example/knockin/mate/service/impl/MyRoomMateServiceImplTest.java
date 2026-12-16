package org.example.knockin.mate.service.impl;

import org.example.knockin.util.service.impl.RoommateScoreQueryService;
import org.example.knockin.chat.service.impl.ChattingScoreQueryService;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import org.example.knockin.alarm.event.RoommateDeleteAlarmEvent;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.event.MemberMateQueryEventListener;
import org.example.knockin.member.service.impl.MemberMateQueryService;
import org.springframework.context.PayloadApplicationEvent;
import java.util.Optional;
import org.example.knockin.chat.entity.ChattingRequired;
import org.example.knockin.chat.entity.ChattingRoom;
import org.example.knockin.chat.entity.ChattingScore;
import org.example.knockin.chat.event.ChattingScoreQueryEventListener;
import org.example.knockin.chat.service.impl.ChattingScoreServiceImpl;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.CommonErrorCode;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.global.exception.MyRoommateErrorCode;
import org.example.knockin.global.util.DateUtils;
import org.example.knockin.mate.dto.CalendarDto;
import org.example.knockin.mate.dto.CalendarInfoDto;
import org.example.knockin.mate.dto.CalendarEditDto;
import org.example.knockin.mate.dto.HouseRuleDto;
import org.example.knockin.mate.dto.HouseRuleListDto;
import org.example.knockin.mate.dto.MyRoommateCardDto;
import org.example.knockin.mate.dto.MyRoommateCalendarDetailDto;
import org.example.knockin.mate.dto.MyRoommateDailyCalendarListDto;
import org.example.knockin.mate.dto.MyRoommateDto;
import org.example.knockin.mate.dto.MyRoommateMonthlyCalendarListDto;
import org.example.knockin.mate.dto.RepeatCalendarDto;
import org.example.knockin.mate.dto.RepeatCalendarModifyDto;
import org.example.knockin.mate.dto.RepeatCalendarModifyType;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RepeatType;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.entity.RoommateRequiredStatus;
import org.example.knockin.mate.entity.RoommateScore;
import org.example.knockin.mate.repository.MyRoommateRepository;
import org.example.knockin.mate.service.impl.CalendarServiceImpl;
import org.example.knockin.mate.service.impl.HouseRuleServiceImpl;
import org.example.knockin.mate.service.impl.MyRoomMateServiceImpl;
import org.example.knockin.mate.service.impl.MyRoommateScoreServiceImpl;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberPrivacy;
import org.example.knockin.member.entity.MemberPrivacyType;
import org.example.knockin.member.event.MemberChatQueryEventListener;
import org.example.knockin.member.event.MemberPrivacyEventListener;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.example.knockin.member.service.impl.MemberChatQueryService;
import org.example.knockin.member.service.impl.MemberPrivacyServiceImpl;
import org.example.knockin.readmodel.event.MemberCompositeQueryEventListener;
import org.example.knockin.readmodel.repository.MemberCompositeQueryRepository;
import org.example.knockin.readmodel.service.MemberCompositeQueryService;
import org.example.knockin.util.event.RoommateScoreQueryEventListener;
import org.example.knockin.util.service.RoommateScoreService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

@ExtendWith(MockitoExtension.class)
@DisplayName("내 룸메이트 서비스")
class MyRoomMateServiceImplTest {

    @Mock
    private MyRoommateRepository myRoommateRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberCompositeQueryRepository memberCompositeQueryRepository;

    @Mock
    private RoommateScoreService roommateScoreService;

    @Mock
    private MemberPrivacyServiceImpl memberPrivacyService;

    @Mock
    private BasicInformationServiceImpl basicInformationService;

    @Mock
    private MyRoommateScoreServiceImpl myRoommateScoreService;

    @Mock
    private CalendarServiceImpl calendarService;

    @Mock
    private HouseRuleServiceImpl houseRuleService;

    @Mock
    private RoommateCategoryServiceImpl roommateCategoryService;

    @Mock
    private ChattingScoreServiceImpl chattingScoreService;

    private MyRoomMateServiceImpl myRoomMateService;
    private AnnotationConfigApplicationContext eventContext;
    private final List<RoommateDeleteAlarmEvent> deleteAlarmEvents = new ArrayList<>();

    @BeforeEach
    void setUpEvents() {
        deleteAlarmEvents.clear();
        eventContext = new AnnotationConfigApplicationContext();
        eventContext.registerBean(MemberCompositeQueryEventListener.class,
                () -> new MemberCompositeQueryEventListener(new MemberCompositeQueryService(
                        memberCompositeQueryRepository, memberRepository, null)));
        eventContext.registerBean(MemberMateQueryEventListener.class,
                () -> new MemberMateQueryEventListener(new MemberMateQueryService(memberRepository, basicInformationService, eventContext)));
        eventContext.addApplicationListener(event -> {
            if (event instanceof PayloadApplicationEvent<?> payload
                    && payload.getPayload() instanceof RoommateDeleteAlarmEvent alarmEvent) {
                deleteAlarmEvents.add(alarmEvent);
                alarmEvent.complete(Boolean.TRUE);
            }
        });
        eventContext.registerBean(ChattingScoreServiceImpl.class, () -> chattingScoreService);
        eventContext.register(ChattingScoreQueryEventListener.class, ChattingScoreQueryService.class);
        eventContext.registerBean(MemberChatQueryEventListener.class,
                () -> new MemberChatQueryEventListener(new MemberChatQueryService(null, null, null, eventContext)));
        eventContext.registerBean(MemberPrivacyEventListener.class,
                () -> new MemberPrivacyEventListener(memberPrivacyService));
        eventContext.registerBean(RoommateScoreQueryEventListener.class,
                () -> new RoommateScoreQueryEventListener(new RoommateScoreQueryService(roommateScoreService)));
        eventContext.refresh();
        myRoomMateService = new MyRoomMateServiceImpl(myRoommateRepository, myRoommateScoreService,
                calendarService, houseRuleService, roommateCategoryService, eventContext);
    }

    @AfterEach
    void closeEvents() {
        eventContext.close();
    }

    @Test
    @DisplayName("캘린더 정보는 동기 이벤트로 두 회원의 기본정보 이름을 조회해 카테고리와 함께 반환한다")
    void findCategoryInfoReturnsRoommatesThroughMemberEvent() {
        RoommateMatchingRequired required = RoommateMatchingRequired.builder()
                .requesterId(11L).requesteeId(22L).build();
        MyRoommate roommate = MyRoommate.builder().id(100L).roommateMatchingRequired(required).build();
        CalendarInfoDto.Response.Category category = CalendarInfoDto.Response.Category.builder()
                .categoryId(1L).name("청소").color("#C0FFEE").build();
        given(myRoommateRepository.findById(100L)).willReturn(Optional.of(roommate));
        given(memberRepository.findAllWithNameRowById(List.of(22L, 11L)))
                .willReturn(List.of(new MemberWithNameRow(11L, "요청자"), new MemberWithNameRow(22L, "수신자")));
        given(roommateCategoryService.findRoommateCalendarCategory(roommate)).willReturn(List.of(category));

        CalendarInfoDto.Response response = myRoomMateService.findCategoryInfo(100L);

        assertThat(response.getRoomMates()).extracting(CalendarInfoDto.Response.Roommate::getMemberId)
                .containsExactly("11", "22");
        assertThat(response.getRoomMates()).extracting(CalendarInfoDto.Response.Roommate::getName)
                .containsExactly("요청자", "수신자");
        assertThat(response.getCategorys()).containsExactly(category);
        verify(memberRepository).findAllWithNameRowById(List.of(22L, 11L));
    }

    @Test
    @DisplayName("룸메이트가 없으면 회원 조회 이벤트를 발행하지 않고 NOT_FOUND를 반환한다")
    void findCategoryInfoRejectsMissingRoommateBeforeMemberLookup() {
        given(myRoommateRepository.findById(100L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> myRoomMateService.findCategoryInfo(100L))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.getErrorCode()).isEqualTo(MyRoommateErrorCode.NOT_FOUND));
        verifyNoInteractions(memberRepository, roommateCategoryService);
    }

    @Test
    @DisplayName("룸메이트를 저장하면 채팅 시점의 양방향 궁합 점수를 룸메이트 점수로 전파한다")
    void savePropagatesChattingScoresToRoommateScores() {
        // Given
        Member requester = Member.builder().id(1L).build();
        Member requestee = Member.builder().id(2L).build();
        ChattingRequired chattingRequired = ChattingRequired.builder()
                .id(10L)
                .requesterId(requester.getId())
                .requesteeId(requestee.getId())
                .build();
        ChattingRoom chattingRoom = ChattingRoom.builder()
                .id(100L)
                .chattingRequired(chattingRequired)
                .build();
        RoommateMatchingRequired matchingRequired = RoommateMatchingRequired.builder()
                .requesterId(requester.getId())
                .requesteeId(requestee.getId())
                .chattingRoomId(chattingRoom.getId())
                .status(RoommateRequiredStatus.ACCEPTED)
                .build();
        ChattingScore requesterScore = ChattingScore.builder().id(201L).score(80).build();
        ChattingScore requesteeScore = ChattingScore.builder().id(202L).score(70).build();

        when(myRoommateRepository.save(any(MyRoommate.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(chattingScoreService.findByChattingRoomId(100L))
                .thenReturn(List.of(requesterScore, requesteeScore));

        // When
        MyRoommate savedMyRoommate = myRoomMateService.save(matchingRequired);

        // Then
        assertThat(savedMyRoommate.getRoommateMatchingRequired()).isSameAs(matchingRequired);
        verify(chattingScoreService).findByChattingRoomId(100L);
        verify(myRoommateScoreService).saveAll(ArgumentMatchers.argThat(roommateScores ->
                roommateScores.size() == 2
                        && roommateScores.stream().allMatch(score -> score.getMyRoommate() == savedMyRoommate)
                        && roommateScores.get(0).getChattingScoreId().equals(requesterScore.getId())
                        && roommateScores.get(1).getChattingScoreId().equals(requesteeScore.getId())
        ));
        verifyNoInteractions(roommateScoreService);
    }

    @Test
    @DisplayName("룸메이트가 존재하면 true를 반환한다")
    void isExistRoomMateTest() {
        // given
        Member member = mock(Member.class);
        given(myRoommateRepository.isExistRoomMate(member.getId())).willReturn(true);

        // when
        boolean result = myRoomMateService.isExistRoomMate(member.getId());

        // then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("내 룸메이트가 있으면 상대 기본 정보와 채팅방과 궁합 점수를 반환한다")
    void findMyRoommateReturnsOpponentInfoChatRoomAndScore() {
        // Given
        Long memberId = 1L;
        Long opponentId = 2L;
        LocalDate opponentBirth = LocalDate.of(2000, 1, 1);
        MyRoommate myRoommate = myRoommate(10L, memberId, opponentId, 100L);
        ChattingScore chattingScore = ChattingScore.builder().id(203L).score(92).build();
        RoommateScore roommateScore = RoommateScore.builder().chattingScoreId(chattingScore.getId()).build();
        ChattingRoomBasicInfoRow basicInfoRow = new ChattingRoomBasicInfoRow(
                opponentId,
                "상대방",
                opponentBirth,
                Gender.FEMALE,
                "opponent-profile.jpg"
        );

        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(memberCompositeQueryRepository.findChatProfile(opponentId)).thenReturn(Optional.of(basicInfoRow));
        when(myRoommateScoreService.findByRoommateIdAndChattingScoreId(10L, 203L)).thenReturn(Optional.of(roommateScore));
        when(chattingScoreService.findByChattingRoomIdAndMemberId(100L, memberId)).thenReturn(Optional.of(chattingScore));

        // When
        MyRoommateCardDto.Response response = myRoomMateService.findMyRoommate(memberId);

        // Then
        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getChatRoomId()).isEqualTo(100L);
        assertThat(response.getScore()).isEqualTo(92);
        assertThat(response.getMyRoommateInfo().getMemberId()).isEqualTo(opponentId);
        assertThat(response.getMyRoommateInfo().getMemberName()).isEqualTo("상대방");
        assertThat(response.getMyRoommateInfo().getMemberAge()).isEqualTo(DateUtils.calculateAge(opponentBirth));
        assertThat(response.getMyRoommateInfo().getGender()).isEqualTo(Gender.FEMALE);
        assertThat(response.getMyRoommateInfo().getMemberProfileImageUrl()).isEqualTo("opponent-profile.jpg");
        verify(memberCompositeQueryRepository).findChatProfile(opponentId);
        verify(myRoommateScoreService).findByRoommateIdAndChattingScoreId(10L, 203L);
        verify(roommateScoreService, never()).calculateSimpleScore(memberId, opponentId);
    }

    @Test
    @DisplayName("저장된 룸메이트 점수가 없으면 현재 프로필 궁합 점수를 반환한다")
    void findMyRoommateFallsBackToCurrentScoreWhenSnapshotDoesNotExist() {
        // Given
        Long memberId = 1L;
        Long opponentId = 2L;
        MyRoommate myRoommate = myRoommate(10L, memberId, opponentId, 100L);
        ChattingRoomBasicInfoRow basicInfoRow = new ChattingRoomBasicInfoRow(
                opponentId,
                "상대방",
                LocalDate.of(2000, 1, 1),
                Gender.FEMALE,
                "opponent-profile.jpg"
        );

        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(memberCompositeQueryRepository.findChatProfile(opponentId)).thenReturn(Optional.of(basicInfoRow));
        when(chattingScoreService.findByChattingRoomIdAndMemberId(100L, memberId)).thenReturn(Optional.empty());
        when(roommateScoreService.calculateSimpleScore(memberId, opponentId)).thenReturn(76);

        // When
        MyRoommateCardDto.Response response = myRoomMateService.findMyRoommate(memberId);

        // Then
        assertThat(response.getScore()).isEqualTo(76);
        verify(roommateScoreService).calculateSimpleScore(memberId, opponentId);
    }

    @Test
    @DisplayName("채팅 점수가 있어도 내 룸메이트와 연결되지 않았으면 현재 점수를 계산한다")
    void findMyRoommateFallsBackWhenChatScoreIsNotLinked() {
        when(myRoommateRepository.findWithRequiredByMemberId(1L))
                .thenReturn(Optional.of(myRoommate(10L, 1L, 2L, 100L)));
        when(memberCompositeQueryRepository.findChatProfile(2L)).thenReturn(Optional.of(
                new ChattingRoomBasicInfoRow(2L, "상대방", LocalDate.of(2000, 1, 1), Gender.FEMALE, "profile.jpg")));
        when(chattingScoreService.findByChattingRoomIdAndMemberId(100L, 1L))
                .thenReturn(Optional.of(ChattingScore.builder().id(203L).score(92).build()));
        when(myRoommateScoreService.findByRoommateIdAndChattingScoreId(10L, 203L))
                .thenReturn(Optional.empty());
        when(roommateScoreService.calculateSimpleScore(1L, 2L)).thenReturn(76);

        assertThat(myRoomMateService.findMyRoommate(1L).getScore()).isEqualTo(76);
        verify(roommateScoreService).calculateSimpleScore(1L, 2L);
    }

    @Test
    @DisplayName("내 룸메이트가 없으면 룸메이트 없음 예외를 던진다")
    void findMyRoommateThrowsWhenMyRoommateDoesNotExist() {
        // Given
        Long memberId = 1L;
        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> myRoomMateService.findMyRoommate(memberId))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.NOT_FOUND));
        verifyNoInteractions(basicInformationService, myRoommateScoreService, roommateScoreService);
    }

    @Test
    @DisplayName("상대 회원의 기본 정보가 없으면 기본 정보 없음 예외를 던진다")
    void findMyRoommateThrowsWhenOpponentBasicInformationDoesNotExist() {
        // Given
        Long memberId = 1L;
        Long opponentId = 2L;
        MyRoommate myRoommate = myRoommate(10L, memberId, opponentId, 100L);
        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(memberCompositeQueryRepository.findChatProfile(opponentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> myRoomMateService.findMyRoommate(memberId))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MemberErrorCode.BASIC_INFO_NOT_FOUND));
        verifyNoInteractions(myRoommateScoreService, roommateScoreService);
    }

    @Test
    @DisplayName("내 룸메이트를 삭제하면 룸메이트를 삭제 처리하고 양쪽 회원의 공개범위를 공개로 변경한다")
    void deleteMyRoommateSoftDeletesMyRoommateAndChangesBothMembersPrivacyPublic() {
        // Given
        Long myRoommateId = 10L;
        Long requesterId = 1L;
        Long requesteeId = 2L;
        MyRoommate myRoommate = myRoommate(myRoommateId, requesterId, requesteeId, 100L);
        MemberPrivacy requesterPrivacy = MemberPrivacy.builder()
                .type(MemberPrivacyType.PRIVATE)
                .build();
        MemberPrivacy requesteePrivacy = MemberPrivacy.builder()
                .type(MemberPrivacyType.PRIVATE)
                .build();

        when(myRoommateRepository.findWithRequiredByMemberId(requesterId)).thenReturn(Optional.of(myRoommate));
        when(memberPrivacyService.findByMemberId(requesterId)).thenReturn(List.of(requesterPrivacy));
        when(memberPrivacyService.findByMemberId(requesteeId)).thenReturn(List.of(requesteePrivacy));

        when(basicInformationService.findLatestBasicInformation(requesterId))
                .thenReturn(BasicInformation.builder().name("요청자").build());

        // When
        MyRoommateDto.Response response = myRoomMateService.deleteMyRoommate(myRoommateId, requesterId);
        assertThat(deleteAlarmEvents).singleElement().satisfies(event -> {
            assertThat(event.getReceiverId()).isEqualTo(requesteeId);
            assertThat(event.getSenderName()).isEqualTo("요청자");
        });

        // Then
        assertThat(myRoommate.getIsDeleted()).isTrue();
        assertThat(requesterPrivacy.getType()).isEqualTo(MemberPrivacyType.PUBLIC);
        assertThat(requesteePrivacy.getType()).isEqualTo(MemberPrivacyType.PUBLIC);
        assertThat(response.getUpdatedAt()).isNotNull();
        verify(memberPrivacyService).findByMemberId(requesterId);
        verify(memberPrivacyService).findByMemberId(requesteeId);
    }

    @Test
    @DisplayName("요청받은 회원이 룸메이트를 삭제해도 양쪽 회원의 공개범위를 공개로 변경한다")
    void deleteMyRoommateByRequesteeChangesBothMembersPrivacyPublic() {
        // Given
        Long myRoommateId = 10L;
        Long requesterId = 1L;
        Long requesteeId = 2L;
        MyRoommate myRoommate = myRoommate(myRoommateId, requesterId, requesteeId, 100L);
        MemberPrivacy requesterPrivacy = MemberPrivacy.builder()
                .type(MemberPrivacyType.PRIVATE)
                .build();
        MemberPrivacy requesteePrivacy = MemberPrivacy.builder()
                .type(MemberPrivacyType.PRIVATE)
                .build();

        when(myRoommateRepository.findWithRequiredByMemberId(requesteeId)).thenReturn(Optional.of(myRoommate));
        when(memberPrivacyService.findByMemberId(requesterId)).thenReturn(List.of(requesterPrivacy));
        when(memberPrivacyService.findByMemberId(requesteeId)).thenReturn(List.of(requesteePrivacy));

        when(basicInformationService.findLatestBasicInformation(requesteeId))
                .thenReturn(BasicInformation.builder().name("수신자").build());

        // When
        myRoomMateService.deleteMyRoommate(myRoommateId, requesteeId);
        assertThat(deleteAlarmEvents).singleElement().satisfies(event -> {
            assertThat(event.getReceiverId()).isEqualTo(requesterId);
            assertThat(event.getSenderName()).isEqualTo("수신자");
        });

        // Then
        assertThat(myRoommate.getIsDeleted()).isTrue();
        assertThat(requesterPrivacy.getType()).isEqualTo(MemberPrivacyType.PUBLIC);
        assertThat(requesteePrivacy.getType()).isEqualTo(MemberPrivacyType.PUBLIC);
        verify(memberPrivacyService).findByMemberId(requesterId);
        verify(memberPrivacyService).findByMemberId(requesteeId);
    }

    @Test
    @DisplayName("삭제하려는 룸메이트 ID가 내 룸메이트와 다르면 삭제 처리와 공개범위 변경을 하지 않는다")
    void deleteMyRoommateRejectsDifferentMyRoommateId() {
        // Given
        Long memberId = 1L;
        MyRoommate myRoommate = myRoommate(10L, memberId, 2L, 100L);
        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));

        // When & Then
        assertThatThrownBy(() -> myRoomMateService.deleteMyRoommate(999L, memberId))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.BAD_REQUEST));
        assertThat(myRoommate.getIsDeleted()).isFalse();
        verifyNoInteractions(memberPrivacyService);
    }

    @Test
    @DisplayName("삭제할 내 룸메이트가 없으면 룸메이트 없음 예외를 던지고 공개범위를 변경하지 않는다")
    void deleteMyRoommateThrowsWhenMyRoommateDoesNotExist() {
        // Given
        Long memberId = 1L;
        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> myRoomMateService.deleteMyRoommate(10L, memberId))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.NOT_FOUND));
        verifyNoInteractions(memberPrivacyService);
    }

    @Test
    @DisplayName("하우스룰 저장 시 내 룸메이트를 조회해 하우스룰 서비스에 전달한다")
    void saveHouseRuleFindsMyRoommateAndDelegates() {
        // Given
        Long memberId = 1L;
        MyRoommate myRoommate = myRoommate(10L, memberId, 2L, 100L);
        HouseRuleDto.Request request = houseRuleRequest("청소", "매주 일요일 청소");
        HouseRuleDto.Response expected = HouseRuleDto.Response.builder()
                .updatedAt(LocalDateTime.of(2026, 7, 9, 12, 0))
                .build();

        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(houseRuleService.save(myRoommate, request, memberId)).thenReturn(expected);

        // When
        HouseRuleDto.Response response = myRoomMateService.saveHouseRule(request, memberId);

        // Then
        assertThat(response).isSameAs(expected);
        verify(houseRuleService).save(myRoommate, request, memberId);
    }

    @Test
    @DisplayName("하우스룰 저장 시 내 룸메이트가 없으면 하우스룰 서비스에 위임하지 않고 예외를 던진다")
    void saveHouseRuleThrowsWhenMyRoommateDoesNotExist() {
        // Given
        Long memberId = 1L;
        HouseRuleDto.Request request = houseRuleRequest("청소", "매주 일요일 청소");
        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> myRoomMateService.saveHouseRule(request, memberId))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.NOT_FOUND));
        verifyNoInteractions(houseRuleService);
    }

    @Test
    @DisplayName("하우스룰 목록 조회 시 내 룸메이트를 조회해 하우스룰 서비스에 전달한다")
    void findHouseRuleListFindsMyRoommateAndDelegates() {
        // Given
        Long memberId = 1L;
        MyRoommate myRoommate = myRoommate(10L, memberId, 2L, 100L);
        List<HouseRuleListDto.Response> expected = List.of(HouseRuleListDto.Response.builder()
                .id(1L)
                .title("청소")
                .contents("매주 일요일 청소")
                .build());

        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(houseRuleService.findList(myRoommate)).thenReturn(expected);

        // When
        List<HouseRuleListDto.Response> response = myRoomMateService.findHouseRuleList(memberId);

        // Then
        assertThat(response).isSameAs(expected);
        verify(houseRuleService).findList(myRoommate);
    }

    @Test
    @DisplayName("일반 일정 저장 시 내 룸메이트를 조회해 캘린더 서비스에 전달한다")
    void saveBasicCalendarFindsMyRoommateAndDelegates() {
        // Given
        Long memberId = 1L;
        MyRoommate myRoommate = myRoommate(10L, memberId, 2L, 100L);
        CalendarDto.Request request = calendarSaveRequest("장보기", "저녁 재료", List.of(memberId, 2L));
        CalendarDto.Response expected = CalendarDto.Response.builder()
                .updatedAt(LocalDateTime.of(2026, 7, 9, 12, 0))
                .build();

        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(calendarService.saveBasic(memberId, myRoommate, request)).thenReturn(expected);

        // When
        CalendarDto.Response response = myRoomMateService.saveBasicCalendar(memberId, request);

        // Then
        assertThat(response).isSameAs(expected);
        verify(calendarService).saveBasic(memberId, myRoommate, request);
    }

    @Test
    @DisplayName("일반 일정 저장 시 내 룸메이트가 없으면 캘린더 서비스에 위임하지 않고 예외를 던진다")
    void saveBasicCalendarThrowsWhenMyRoommateDoesNotExist() {
        // Given
        Long memberId = 1L;
        CalendarDto.Request request = calendarSaveRequest("장보기", "저녁 재료", List.of(memberId));
        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> myRoomMateService.saveBasicCalendar(memberId, request))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.NOT_FOUND));
        verifyNoInteractions(calendarService);
    }

    @Test
    @DisplayName("특정일 일정 조회 시 내 룸메이트를 조회해 캘린더 서비스에 전달한다")
    void findDailyCalendarListFindsMyRoommateAndDelegates() {
        // Given
        Long memberId = 1L;
        MyRoommate myRoommate = myRoommate(10L, memberId, 2L, 100L);
        MyRoommateDailyCalendarListDto.Response expected = MyRoommateDailyCalendarListDto.Response.builder()
                .targetDay(LocalDate.of(2026, 7, 12))
                .calendars(List.of())
                .build();

        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(calendarService.findDailyList(myRoommate, 2026, 7, 12)).thenReturn(expected);

        // When
        MyRoommateDailyCalendarListDto.Response response = myRoomMateService.findDailyCalendarList(memberId, 2026, 7, 12);

        // Then
        assertThat(response).isSameAs(expected);
        verify(calendarService).findDailyList(myRoommate, 2026, 7, 12);
    }

    @Test
    @DisplayName("월별 일정 조회 시 내 룸메이트를 조회해 캘린더 서비스에 전달한다")
    void findMyMonthlyCalendarListFindsMyRoommateAndDelegates() {
        // Given
        Long memberId = 1L;
        MyRoommate myRoommate = myRoommate(10L, memberId, 2L, 100L);
        MyRoommateMonthlyCalendarListDto.Response expected = MyRoommateMonthlyCalendarListDto.Response.builder()
                .calendarDays(List.of())
                .build();

        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(calendarService.findMyMonthlyList(myRoommate, 2026, 7)).thenReturn(expected);

        // When
        MyRoommateMonthlyCalendarListDto.Response response = myRoomMateService.findMyMonthlyCalendarList(memberId, 2026, 7);

        // Then
        assertThat(response).isSameAs(expected);
        verify(calendarService).findMyMonthlyList(myRoommate, 2026, 7);
    }

    @Test
    @DisplayName("상세 조회 시 활성 룸메이트 관계와 회차 시작일을 캘린더 서비스에 전달한다")
    void findCalendarDetailFindsMyRoommateAndDelegates() {
        MyRoommate myRoommate = myRoommate(10L, 1L, 2L, 100L);
        LocalDate occurrenceDate = LocalDate.of(2026, 7, 12);
        MyRoommateCalendarDetailDto.Response expected = MyRoommateCalendarDetailDto.Response.builder().build();
        given(myRoommateRepository.findWithRequiredByMemberId(1L)).willReturn(Optional.of(myRoommate));
        given(calendarService.findCalendarDetail(1L, 10L, 200L, occurrenceDate)).willReturn(expected);

        assertThat(myRoomMateService.findCalendarDetail(1L, 200L, 2026, 7, 12)).isSameAs(expected);
    }

    @Test
    @DisplayName("활성 룸메이트 관계가 없으면 일정 상세를 조회하지 않는다")
    void findCalendarDetailRejectsRequesterWithoutMyRoommate() {
        given(myRoommateRepository.findWithRequiredByMemberId(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> myRoomMateService.findCalendarDetail(1L, 200L, null, null, null))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.NOT_FOUND));
        verifyNoInteractions(calendarService);
    }

    @Test
    @DisplayName("상세 조회에 일부 날짜 필드만 보내거나 존재하지 않는 날짜를 보내면 거부한다")
    void findCalendarDetailRejectsInvalidDate() {
        assertThatThrownBy(() -> myRoomMateService.findCalendarDetail(1L, 200L, 2026, 2, null))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.BAD_REQUEST));
        assertThatThrownBy(() -> myRoomMateService.findCalendarDetail(1L, 200L, 2026, 2, 29))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.BAD_REQUEST));
        verifyNoInteractions(myRoommateRepository, calendarService);
    }

    @Test
    @DisplayName("캘린더 편집 폼 조회 시 내 룸메이트를 조회해 캘린더 서비스에 전달한다")
    void getRoommateCalendarEditFormFindsMyRoommateAndDelegates() {
        // Given
        Long memberId = 1L;
        MyRoommate myRoommate = myRoommate(10L, memberId, 2L, 100L);
        CalendarEditDto.Response expected = CalendarEditDto.Response.builder()
                .repeatType(List.of(RepeatType.WEEKLY))
                .members(List.of())
                .categoryNames(List.of("청소"))
                .build();

        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(calendarService.getEditForm(memberId, myRoommate)).thenReturn(expected);

        // When
        CalendarEditDto.Response response = myRoomMateService.getRoommateCalendarEditForm(memberId);

        // Then
        assertThat(response).isSameAs(expected);
        verify(calendarService).getEditForm(memberId, myRoommate);
    }

    @Test
    @DisplayName("반복 일정 수정 시 내 룸메이트를 조회해 캘린더 서비스에 전달한다")
    void modifyRepeatCalendarFindsMyRoommateAndDelegates() {
        // Given
        Long memberId = 1L;
        Long calendarId = 100L;
        MyRoommate myRoommate = myRoommate(10L, memberId, 2L, 100L);
        RepeatCalendarModifyDto.Request request = repeatModifyRequest(List.of(memberId, 2L));
        RepeatCalendarModifyDto.Response expected = RepeatCalendarModifyDto.Response.builder()
                .updatedAt(LocalDateTime.of(2026, 7, 9, 12, 0))
                .build();

        when(myRoommateRepository.findWithRequiredByMemberId(memberId)).thenReturn(Optional.of(myRoommate));
        when(calendarService.modifyRepeat(memberId, calendarId, myRoommate, request)).thenReturn(expected);

        // When
        RepeatCalendarModifyDto.Response response = myRoomMateService.modifyRepeatCalendar(memberId, calendarId, request);

        // Then
        assertThat(response).isSameAs(expected);
        verify(calendarService).modifyRepeat(memberId, calendarId, myRoommate, request);
    }

    private HouseRuleDto.Request houseRuleRequest(String title, String contents) {
        HouseRuleDto.Request request = new HouseRuleDto.Request();
        request.setTitle(title);
        request.setContents(contents);
        return request;
    }

    private CalendarDto.Request calendarSaveRequest(String title, String contents, List<Long> memberIds) {
        CalendarDto.Request request = new CalendarDto.Request();
        request.setCalendar(calendarInfo(title, contents));
        request.setCategoryId(20L);
        request.setMemberIds(memberIds);
        return request;
    }

    private CalendarDto.CalendarInfoDto calendarInfo(String title, String contents) {
        return CalendarDto.CalendarInfoDto.builder()
                .myRoommateId(10L)
                .title(title)
                .contents(contents)
                .startDate(LocalDateTime.of(2026, 7, 12, 9, 0))
                .endDate(LocalDateTime.of(2026, 7, 12, 10, 0))
                .build();
    }

    private RepeatCalendarModifyDto.Request repeatModifyRequest(List<Long> memberIds) {
        RepeatCalendarModifyDto.OriginalCalendar originalCalendar = new RepeatCalendarModifyDto.OriginalCalendar();
        originalCalendar.setStartDate(LocalDateTime.of(2026, 7, 12, 9, 0));
        originalCalendar.setEndDate(LocalDateTime.of(2026, 7, 12, 10, 0));

        RepeatCalendarModifyDto.Request request = new RepeatCalendarModifyDto.Request();
        request.setCalendar(calendarInfo("청소", "거실 청소"));
        request.setCategoryName("청소");
        request.setRepeatInfo(RepeatCalendarDto.RepeatCalendarInfo.builder()
                .endDate(LocalDateTime.of(2026, 8, 12, 10, 0))
                .repeatType(RepeatType.WEEKLY)
                .build());
        request.setMemberIds(memberIds);
        request.setModifyType(RepeatCalendarModifyType.THIS);
        request.setOriginalCalendar(originalCalendar);
        return request;
    }

    private MyRoommate myRoommate(Long myRoommateId, Long requesterId, Long requesteeId, Long chatRoomId) {
        Member requester = Member.builder().id(requesterId).build();
        Member requestee = Member.builder().id(requesteeId).build();
        ChattingRoom chattingRoom = ChattingRoom.builder()
                .id(chatRoomId)
                .build();
        RoommateMatchingRequired matchingRequired = RoommateMatchingRequired.builder()
                .requesterId(requester.getId())
                .requesteeId(requestee.getId())
                .chattingRoomId(chattingRoom.getId())
                .status(RoommateRequiredStatus.ACCEPTED)
                .build();

        return MyRoommate.builder()
                .id(myRoommateId)
                .roommateMatchingRequired(matchingRequired)
                .isDeleted(false)
                .build();
    }
}
