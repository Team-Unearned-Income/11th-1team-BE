package org.example.knockin.life.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.util.List;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.LifePatternErrorCode;
import org.example.knockin.life.entity.*;
import org.example.knockin.life.repository.*;
import org.example.knockin.life.repository.row.LifePatternInformationValueRow;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.service.impl.LifeChatQueryService;
import org.example.knockin.life.service.impl.MatchingPreferencesQueryService;
import org.example.knockin.life.service.impl.MemberLifePatternService;
import org.example.knockin.life.service.impl.PreferenceConditionServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class LifeScoreQueryEventTest {
    private final MemberLifePatternService lifestyleService = mock(MemberLifePatternService.class);
    private final PreferenceConditionServiceImpl preferenceService = mock(PreferenceConditionServiceImpl.class);
    private final MemberLifePatternRepository lifestyles = mock(MemberLifePatternRepository.class);
    private final MemberLifePatternLogRepository lifestyleLogs = mock(MemberLifePatternLogRepository.class);
    private final PreferenceConditionRepository conditions = mock(PreferenceConditionRepository.class);
    private final PreferenceConditionWeightRepository weights = mock(PreferenceConditionWeightRepository.class);
    private final PreferenceConditionLogRepository conditionLogs = mock(PreferenceConditionLogRepository.class);
    private final PreferenceConditionWeightLogRepository weightLogs = mock(PreferenceConditionWeightLogRepository.class);
    private final LifePatternInformationRepository information = mock(LifePatternInformationRepository.class);
    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.registerBean(LifeChatQueryEventListener.class, () -> new LifeChatQueryEventListener(new LifeChatQueryService(lifestyleService, lifestyleLogs, conditionLogs, weightLogs, lifestyles, information)));
        context.registerBean(MatchingPreferencesQueryEventListener.class, () -> new MatchingPreferencesQueryEventListener(new MatchingPreferencesQueryService(
                preferenceService, conditions, weights, conditionLogs, weightLogs)));
        context.refresh();
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void scoreQueriesPreserveUnfilteredPatternsAndReturnDetachedRows() {
        LifePattern pattern = LifePattern.builder().id(1000L).name("청결").dtype(LifePatternType.SCALE).isDeleted(true).build();
        LifePatternInformation value = LifePatternInformation.builder().id(1001L).lifePattern(pattern).dvalue("3").description("보통").build();
        when(lifestyles.findAllByMemberIdIn(List.of(1L))).thenReturn(List.of(
                MemberLifePattern.builder().id(11L).memberId(1L).lifePatternInformation(value).build()));
        when(conditions.findByMemberId(1L)).thenReturn(List.of(
                PreferenceCondition.builder().id(21L).memberId(1L).lifePatternInformation(value).build()));
        when(weights.findAllByMemberId(1L)).thenReturn(List.of(
                PreferenceConditionWeight.builder().id(31L).memberId(1L).lifePattern(pattern).build()));

        assertThat(new MatchingLifestylesQueryEvent.ForScore(List.of(1L)).publish(context)).containsExactly(
                new MatchingLifestyleRow(1L, 11L, 1000L, 1001L, "청결", "3", "보통", LifePatternType.SCALE, null));
        MatchingPreferencesQueryEvent.Details preferences = new MatchingPreferencesQueryEvent.ForScore(1L).publish(context);
        assertThat(preferences.conditions()).singleElement().satisfies(row -> {
            assertThat(row.lifePatternInformationId()).isEqualTo(1001L);
            assertThat(row.value()).isEqualTo("3");
        });
        assertThat(preferences.weights()).singleElement().satisfies(row -> assertThat(row.lifePatternId()).isEqualTo(1000L));
        verifyNoInteractions(lifestyleService, preferenceService);
    }

    @Test
    void snapshotRequiresEvaluatorDegreeButAllowsMissingTarget() {
        when(lifestyleLogs.findLatestLogsWithFetchByMemberId(1L)).thenReturn(List.of());
        assertThatThrownBy(() -> new MatchingLifestylesQueryEvent.Snapshot(1L, true).publish(context))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", LifePatternErrorCode.DEGREE_NOT_FOUND);
        assertThat(new MatchingLifestylesQueryEvent.Snapshot(1L, false).publish(context)).isEmpty();

        when(lifestyleLogs.findLatestLogsWithFetchByMemberId(1L)).thenReturn(List.of(
                MemberLifePatternLog.builder().id(11L).memberId(1L).build()));
        assertThatThrownBy(() -> new MatchingLifestylesQueryEvent.Snapshot(1L, true).publish(context))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", LifePatternErrorCode.DEGREE_NOT_FOUND);
    }

    @Test
    void snapshotRestrictsPreferenceLogsToCurrentInformationIds() {
        LifePattern pattern = LifePattern.builder().id(1000L).name("청결").dtype(LifePatternType.SCALE).build();
        LifePatternInformation value = LifePatternInformation.builder().id(1001L).lifePattern(pattern).dvalue("3").build();
        when(conditions.findLifeInformationIdByMemberId(1L)).thenReturn(List.of(1001L));
        when(conditionLogs.findLatestLogsWithFetchByMemberId(1L, List.of(1001L))).thenReturn(List.of(
                PreferenceConditionLog.builder().id(21L).memberId(1L).lifePatternInformation(value).build()));
        when(weightLogs.findLatestLogsWithFetchByMemberId(1L)).thenReturn(List.of(
                PreferenceConditionWeightLog.builder().id(31L).memberId(1L).lifePattern(pattern).build()));

        MatchingPreferencesQueryEvent.Details result = new MatchingPreferencesQueryEvent.Snapshot(1L).publish(context);
        assertThat(result.conditions()).singleElement().satisfies(row -> assertThat(row.lifePatternInformationId()).isEqualTo(1001L));
        assertThat(result.weights()).singleElement().satisfies(row -> assertThat(row.lifePatternId()).isEqualTo(1000L));
        verify(conditionLogs).findLatestLogsWithFetchByMemberId(1L, List.of(1001L));
        verifyNoInteractions(preferenceService);
    }

    @Test
    void scaleQueryReturnsAllValuesSynchronously() {
        List<LifePatternInformationValueRow> values = List.of(
                new LifePatternInformationValueRow(1000L, "1"), new LifePatternInformationValueRow(1000L, "5"));
        when(information.findAllValueRowsByLifePatternIdIn(List.of(1000L))).thenReturn(values);
        assertThat(new LifePatternInformationValuesQueryEvent(List.of(1000L)).publish(context)).containsExactlyElementsOf(values);
    }
}
