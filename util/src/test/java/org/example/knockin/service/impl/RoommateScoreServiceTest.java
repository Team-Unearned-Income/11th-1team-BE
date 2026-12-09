package org.example.knockin.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import org.springframework.context.ApplicationEventPublisher;
import org.example.knockin.life.event.MatchingLifestylesQueryEvent;
import org.example.knockin.life.event.MatchingPreferencesQueryEvent;
import org.example.knockin.life.event.LifePatternInformationValuesQueryEvent;
import org.example.knockin.util.service.impl.ScaleScoreCalc;
import org.example.knockin.util.service.impl.BooleanScoreCalc;
import java.util.Map;
import java.util.Optional;
import org.example.knockin.global.exception.AuthErrorCode;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.util.service.impl.JavaRoommateScoreV2Service;
import org.example.knockin.util.service.impl.SingleChoiceScoreCalc;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import org.example.knockin.util.dto.Compatibility;
import org.example.knockin.life.entity.LifePatternType;
import org.example.knockin.util.service.impl.JavaRoommateScoreService;
import org.example.knockin.util.service.impl.RoommateScorePolicy;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.life.repository.row.LifePatternInformationValueRow;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("룸메이트 궁합 점수 서비스")
class RoommateScoreServiceTest {
    private final Map<List<Long>, List<MatchingLifestyleRow>> lifestyleResults = new HashMap<>();
    private final Map<List<Long>, List<MatchingPreferenceConditionRow>> conditionResults = new HashMap<>();
    private final Map<List<Long>, List<MatchingPreferenceConditionWeightRow>> weightResults = new HashMap<>();
    private final Map<List<Long>, List<LifePatternInformationValueRow>> valueResults = new HashMap<>();
    private final Map<Long, List<MatchingLifestyleRow>> snapshotLifestyles = new HashMap<>();
    private final Map<Long, MatchingPreferencesQueryEvent.Details> snapshotPreferences = new HashMap<>();
    private final List<Object> publishedEvents = new ArrayList<>();
    private final ApplicationEventPublisher publisher = this::handle;

    private JavaRoommateScoreService roommateScoreService;

    @BeforeEach
    void setUp() {
        RoommateScorePolicy roommateScorePolicy = new RoommateScorePolicy();
        roommateScorePolicy.setPerfectScore(100);
        roommateScorePolicy.setImportantPatternMultiplier(2);

        roommateScoreService = new JavaRoommateScoreService(publisher, roommateScorePolicy);
    }

    @Test
    @DisplayName("선호조건, 기본 생활패턴, 중요항목을 반영해 100점 만점 정수 점수를 계산한다")
    void calculateScoresUsesPreferenceFallbackScaleGapAndImportanceBonus() {
        // Given
        Long requesterId = 1L;
        Long targetId = 2L;

        List<MatchingLifestyleRow> lifestyles = List.of(
                lifestyle(requesterId, 11L, 101L, 1001L, "청결 민감도", "3", LifePatternType.SCALE),
                lifestyle(requesterId, 12L, 102L, 2001L, "흡연", "NON_SMOKING", LifePatternType.SINGLE_CHOICE),
                lifestyle(requesterId, 13L, 103L, 3001L, "반려동물", "YES", LifePatternType.SINGLE_CHOICE),
                lifestyle(targetId, 21L, 101L, 1002L, "청결 민감도", "4", LifePatternType.SCALE),
                lifestyle(targetId, 22L, 102L, 2002L, "흡연", "SMOKING", LifePatternType.SINGLE_CHOICE),
                lifestyle(targetId, 23L, 103L, 3001L, "반려동물", "YES", LifePatternType.SINGLE_CHOICE)
        );

        List<MatchingPreferenceConditionRow> conditions = List.of(
                condition(requesterId, 31L, 102L, 2001L, "흡연", "NON_SMOKING", LifePatternType.SINGLE_CHOICE),
                condition(requesterId, 32L, 102L, 2002L, "흡연", "SMOKING", LifePatternType.SINGLE_CHOICE)
        );

        List<MatchingPreferenceConditionWeightRow> weights = List.of(
                new MatchingPreferenceConditionWeightRow(requesterId, 41L, 101L, "청결 민감도", null),
                new MatchingPreferenceConditionWeightRow(requesterId, 42L, 102L, "흡연", null)
        );

        List<Long> lookupMemberIds = List.of(targetId, requesterId);
        lifestyleResults.put(lookupMemberIds, lifestyles);
        conditionResults.put(lookupMemberIds, conditions);
        weightResults.put(lookupMemberIds, weights);
        valueResults.put(List.of(101L), List.of(
                        new LifePatternInformationValueRow(101L, "1"),
                        new LifePatternInformationValueRow(101L, "2"),
                        new LifePatternInformationValueRow(101L, "3"),
                        new LifePatternInformationValueRow(101L, "4"),
                        new LifePatternInformationValueRow(101L, "5")
                ));

        // When
        Map<Long, Compatibility> scores = roommateScoreService.calculateScores(requesterId, List.of(targetId));
        Map<Long, Integer> simpleScores = roommateScoreService.calculateSimpleScores(requesterId, List.of(targetId));

        // Then
        assertThat(scores.get(targetId).getTotalScore()).isEqualTo(90);
        assertThat(scores.get(targetId).getLifeStyleInfo())
                .extracting(Compatibility.LifeStyleInfo::getName, Compatibility.LifeStyleInfo::getPercent)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple("청결 민감도", 75),
                        org.assertj.core.groups.Tuple.tuple("흡연", 100),
                        org.assertj.core.groups.Tuple.tuple("반려동물", 100)
                );
        assertThat(simpleScores).containsEntry(targetId, 90);
    }

    @Test
    @DisplayName("BOOLEAN 타입은 선호조건 value와 대상 value를 비교해 계산한다")
    void calculateBooleanSimilarityUsesValue() {
        // Given
        Long requesterId = 1L;
        Long targetId = 2L;

        List<MatchingLifestyleRow> lifestyles = List.of(
                lifestyle(requesterId, 11L, 101L, 1001L, "아침형 인간", "true", LifePatternType.BOOLEAN),
                lifestyle(targetId, 21L, 101L, 1002L, "아침형 인간", "false", LifePatternType.BOOLEAN)
        );
        List<MatchingPreferenceConditionRow> conditions = List.of(
                condition(requesterId, 31L, 101L, 1002L, "아침형 인간", "false", LifePatternType.BOOLEAN)
        );

        List<Long> lookupMemberIds = List.of(targetId, requesterId);
        lifestyleResults.put(lookupMemberIds, lifestyles);
        conditionResults.put(lookupMemberIds, conditions);
        weightResults.put(lookupMemberIds, List.of());

        // When
        Map<Long, Compatibility> scores = roommateScoreService.calculateScores(requesterId, List.of(targetId));

        // Then
        assertThat(scores.get(targetId).getTotalScore()).isEqualTo(100);
        assertThat(scores.get(targetId).getLifeStyleInfo())
                .extracting(Compatibility.LifeStyleInfo::getName, Compatibility.LifeStyleInfo::getPercent)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("아침형 인간", 100));
    }

    @Test
    @DisplayName("조회자 생활패턴이 없으면 점수를 계산하지 않는다")
    void calculateScoresReturnsEmptyWhenRequesterLifestyleDoesNotExist() {
        // Given
        lifestyleResults.put(List.of(2L, 1L), List.of());
        conditionResults.put(List.of(2L, 1L), List.of());
        weightResults.put(List.of(2L, 1L), List.of());

        // When
        Map<Long, Compatibility> scores = roommateScoreService.calculateScores(1L, List.of(2L));

        // Then
        assertThat(scores).isEmpty();
    }

    @Test
    @DisplayName("회원 ID만 받아 필요한 점수 계산 데이터를 벌크 조회한 뒤 점수를 계산한다")
    void calculateScoresByIdsLoadsRowsAndCalculatesScores() {
        // Given
        Long requesterId = 1L;
        Long targetId = 2L;
        List<Long> lookupMemberIds = List.of(targetId, requesterId);

        List<MatchingLifestyleRow> lifestyles = List.of(
                lifestyle(requesterId, 11L, 101L, 1001L, "청결 민감도", "3", LifePatternType.SCALE),
                lifestyle(targetId, 21L, 101L, 1002L, "청결 민감도", "4", LifePatternType.SCALE)
        );

        lifestyleResults.put(lookupMemberIds, lifestyles);
        conditionResults.put(lookupMemberIds, List.of());
        weightResults.put(lookupMemberIds, List.of());
        valueResults.put(List.of(101L), List.of(
                        new LifePatternInformationValueRow(101L, "1"),
                        new LifePatternInformationValueRow(101L, "2"),
                        new LifePatternInformationValueRow(101L, "3"),
                        new LifePatternInformationValueRow(101L, "4"),
                        new LifePatternInformationValueRow(101L, "5")
                ));

        // When
        Map<Long, Compatibility> scores = roommateScoreService.calculateScores(requesterId, List.of(targetId));

        // Then
        assertThat(scores.get(targetId).getTotalScore()).isEqualTo(75);
        assertThat(publishedEvents).hasSize(3);
        assertThat(publishedEvents.get(0)).isInstanceOf(MatchingLifestylesQueryEvent.class);
        assertThat(((MatchingLifestylesQueryEvent) publishedEvents.get(0)).getMemberIds()).containsExactly(targetId, requesterId);
        assertThat(publishedEvents.get(1)).isInstanceOf(MatchingPreferencesQueryEvent.class);
        assertThat(((MatchingPreferencesQueryEvent) publishedEvents.get(1)).getMemberIds()).containsExactly(targetId, requesterId);
        assertThat(publishedEvents.get(2)).isInstanceOf(LifePatternInformationValuesQueryEvent.class);
    }

    @Test
    @DisplayName("저장된 로그로 양방향 궁합 점수를 계산한다")
    void calculateSnapshotScorePreservesEvaluatorDirectionAndPreferences() {
        // Given
        snapshotLifestyles.put(1L, List.of(
                lifestyle(1L, 11L, 101L, 1001L, "흡연", "NON_SMOKING", LifePatternType.SINGLE_CHOICE),
                lifestyle(1L, 12L, 102L, 2001L, "반려동물", "YES", LifePatternType.SINGLE_CHOICE)));
        snapshotLifestyles.put(2L, List.of(
                lifestyle(2L, 21L, 101L, 1002L, "흡연", "SMOKING", LifePatternType.SINGLE_CHOICE),
                lifestyle(2L, 22L, 102L, 2001L, "반려동물", "YES", LifePatternType.SINGLE_CHOICE)));
        snapshotPreferences.put(1L, new MatchingPreferencesQueryEvent.Details(List.of(
                condition(1L, 31L, 101L, 1001L, "흡연", "NON_SMOKING", LifePatternType.SINGLE_CHOICE),
                condition(1L, 32L, 101L, 1002L, "흡연", "SMOKING", LifePatternType.SINGLE_CHOICE)),
                List.of(new MatchingPreferenceConditionWeightRow(1L, 41L, 101L, "흡연", null))));

        assertThat(List.of(roommateScoreService.calculateSnapshotScore(1L, 2L),
                roommateScoreService.calculateSnapshotScore(2L, 1L))).containsExactly(100, 50);
        assertThat(publishedEvents).anySatisfy(event -> {
            assertThat(event).isInstanceOf(MatchingLifestylesQueryEvent.Snapshot.class);
            assertThat(((MatchingLifestylesQueryEvent.Snapshot) event).isRequireDegree()).isTrue();
        });
    }

    @Test
    @DisplayName("V2는 회원 Repository로 대상을 조회하고 선호조건을 우선하여 계산한다")
    void v2CalculatesScoresUsingExistingMembersAndPreferenceOverride() {
        MemberRepository members = mock(MemberRepository.class);
        JavaRoommateScoreV2Service service = new JavaRoommateScoreV2Service(
                publisher, List.of(new SingleChoiceScoreCalc()), members);
        Member requester = member(1L);
        Member target = member(2L);
        when(members.findById(1L)).thenReturn(Optional.of(requester));
        when(members.findAllById(List.of(2L, 99L))).thenReturn(List.of(target));
        lifestyleResults.put(List.of(1L), List.of(lifestyle(1L, 11L, 101L, 1001L, "흡연", "NON_SMOKING", LifePatternType.SINGLE_CHOICE)));
        conditionResults.put(List.of(1L), List.of(condition(1L, 31L, 101L, 1002L, "흡연", "SMOKING", LifePatternType.SINGLE_CHOICE)));
        lifestyleResults.put(List.of(2L), List.of(lifestyle(2L, 21L, 101L, 1002L, "흡연", "SMOKING", LifePatternType.SINGLE_CHOICE)));

        Map<Long, Integer> scores = service.calculateSimpleScores(1L, List.of(2L, 99L));

        assertThat(scores).containsExactlyEntriesOf(Map.of(2L, 100));
        assertThat(publishedEvents).noneMatch(event -> event instanceof MatchingLifestylesQueryEvent.Snapshot
                || event instanceof MatchingPreferencesQueryEvent.Snapshot);
    }

    @Test
    @DisplayName("V2는 요청 회원이 없으면 기존 회원 없음 오류를 유지한다")
    void v2RejectsMissingRequester() {
        MemberRepository members = mock(MemberRepository.class);
        JavaRoommateScoreV2Service service = new JavaRoommateScoreV2Service(
                publisher, List.of(), members);
        when(members.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.calculateScore(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", AuthErrorCode.MEMBER_NOT_FOUND);
        assertThat(publishedEvents).isEmpty();
    }

    @Test
    @DisplayName("V2는 SCALE 범위와 중요항목을 반영하고 대상에 없는 항목은 0점으로 계산한다")
    void v2PreservesScaleWeightsAndMissingPatterns() {
        JavaRoommateScoreV2Service service = new JavaRoommateScoreV2Service(
                publisher, List.of(new ScaleScoreCalc(publisher), new BooleanScoreCalc()), mock(MemberRepository.class));
        valueResults.put(List.of(1000L), List.of(
                new LifePatternInformationValueRow(1000L, "1"),
                new LifePatternInformationValueRow(1000L, "5")));

        Compatibility score = service.calculateScores(List.of(
                        lifestyle(1L, 11L, 1000L, 1001L, "청결", "3", LifePatternType.SCALE),
                        lifestyle(1L, 12L, 2000L, 2001L, "아침형", "true", LifePatternType.BOOLEAN),
                        lifestyle(1L, 13L, 3000L, 3001L, "반려동물", "true", LifePatternType.BOOLEAN)),
                List.of(lifestyle(2L, 21L, 1000L, 1002L, "청결", "4", LifePatternType.SCALE),
                        lifestyle(2L, 22L, 2000L, 2001L, "아침형", "true", LifePatternType.BOOLEAN)),
                List.of(new MatchingPreferenceConditionWeightRow(1L, 31L, Long.valueOf("1000"), "청결", null)));

        assertThat(score.getTotalScore()).isEqualTo(63);
        assertThat(score.getLifeStyleInfo()).extracting(Compatibility.LifeStyleInfo::getPercent)
                .containsExactly(75, 100, 0);
    }

    @Test
    @DisplayName("동기 이벤트 응답이 없으면 빈 데이터로 계산하지 않고 오류를 발생시킨다")
    void missingListenerFailsExplicitly() {
        JavaRoommateScoreService service = new JavaRoommateScoreService(event -> {}, new RoommateScorePolicy());
        assertThatThrownBy(() -> service.calculateScores(1L, List.of(2L)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("synchronously");
    }

    private MatchingLifestyleRow lifestyle(
            Long memberId,
            Long lifestyleId,
            Long lifePatternId,
            Long lifePatternInformationId,
            String name,
            String value,
            LifePatternType type
    ) {
        return new MatchingLifestyleRow(
                memberId,
                lifestyleId,
                lifePatternId,
                lifePatternInformationId,
                name,
                value,
                value,
                type,
                null
        );
    }

    private MatchingPreferenceConditionRow condition(
            Long memberId,
            Long conditionId,
            Long lifePatternId,
            Long lifePatternInformationId,
            String name,
            String value,
            LifePatternType type
    ) {
        return new MatchingPreferenceConditionRow(
                memberId,
                conditionId,
                lifePatternId,
                lifePatternInformationId,
                name,
                value,
                value,
                type,
                null
        );
    }

    private Member member(Long id) {
        return Member.builder()
                .id(id)
                .providerId("provider-" + id)
                .role(MemberRole.USER)
                .build();
    }

    private void handle(Object event) {
        publishedEvents.add(event);
        if (event instanceof MatchingLifestylesQueryEvent query) {
            query.complete(lifestyleResults.getOrDefault(query.getMemberIds(), List.of()));
        } else if (event instanceof MatchingLifestylesQueryEvent.ForScore query) {
            query.complete(lifestyleResults.getOrDefault(query.getMemberIds(), List.of()));
        } else if (event instanceof MatchingPreferencesQueryEvent query) {
            query.complete(new MatchingPreferencesQueryEvent.Details(
                    conditionResults.getOrDefault(query.getMemberIds(), List.of()),
                    weightResults.getOrDefault(query.getMemberIds(), List.of())));
        } else if (event instanceof MatchingPreferencesQueryEvent.ForScore query) {
            query.complete(new MatchingPreferencesQueryEvent.Details(
                    conditionResults.getOrDefault(List.of(query.getMemberId()), List.of()),
                    weightResults.getOrDefault(List.of(query.getMemberId()), List.of())));
        } else if (event instanceof MatchingLifestylesQueryEvent.Snapshot query) {
            query.complete(snapshotLifestyles.getOrDefault(query.getMemberId(), List.of()));
        } else if (event instanceof MatchingPreferencesQueryEvent.Snapshot query) {
            query.complete(snapshotPreferences.getOrDefault(query.getMemberId(),
                    new MatchingPreferencesQueryEvent.Details(List.of(), List.of())));
        } else if (event instanceof LifePatternInformationValuesQueryEvent query) {
            query.complete(valueResults.getOrDefault(query.getLifePatternIds(), List.of()));
        } else {
            throw new AssertionError("Unexpected event: " + event);
        }
    }
}
