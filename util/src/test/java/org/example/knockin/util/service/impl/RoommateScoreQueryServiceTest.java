package org.example.knockin.util.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.example.knockin.util.dto.Compatibility;
import org.example.knockin.util.service.RoommateScoreService;
import org.junit.jupiter.api.Test;

class RoommateScoreQueryServiceTest {
    private final RoommateScoreService calculator = mock(RoommateScoreService.class);
    private final RoommateScoreQueryService service = new RoommateScoreQueryService(calculator);

    @Test
    void returnsImmutableSnapshotWithoutDroppingMissingCompatibility() {
        Map<Long, Compatibility> scores = new HashMap<>();
        scores.put(2L, null);
        when(calculator.calculateScores(1L, List.of(2L))).thenReturn(scores);

        Map<Long, Compatibility> result = service.findCompatibilities(1L, List.of(2L));
        scores.clear();

        assertThat(result).containsKey(2L);
        assertThat(result.get(2L)).isNull();
        assertThatThrownBy(() -> result.put(3L, null)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void representsMissingResultsAsEmptyCollectionsAndOptional() {
        when(calculator.calculateScores(1L, List.of(2L))).thenReturn(null);
        when(calculator.calculateScore(1L, 2L)).thenReturn(null);

        assertThat(service.findCompatibilities(1L, List.of(2L))).isEmpty();
        assertThat(service.findCompatibility(1L, 2L)).isEmpty();
    }

    @Test
    void preservesCalculationFailures() {
        IllegalStateException failure = new IllegalStateException("calculation failed");
        when(calculator.calculateScores(1L, List.of(2L))).thenThrow(failure);

        assertThatThrownBy(() -> service.findCompatibilities(1L, List.of(2L))).isSameAs(failure);
    }
}
