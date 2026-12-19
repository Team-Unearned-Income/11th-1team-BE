package org.example.knockin.life.dto;

import java.util.List;
import org.example.knockin.life.event.MatchingPreferencesQueryEvent;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;

public record MatchingPreferencesDto(
        List<MatchingPreferenceConditionRow> conditions,
        List<MatchingPreferenceConditionWeightRow> weights
) implements MatchingPreferencesQueryEvent.Details {
    public MatchingPreferencesDto {
        conditions = List.copyOf(conditions);
        weights = List.copyOf(weights);
    }
}
