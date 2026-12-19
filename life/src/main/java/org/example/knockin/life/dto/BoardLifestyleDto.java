package org.example.knockin.life.dto;

import java.util.List;
import org.example.knockin.life.event.MemberBoardLifestyleQueryEvent;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;

public record BoardLifestyleDto(
        List<MatchingLifestyleRow> lifestyles,
        List<MatchingPreferenceConditionRow> conditions,
        List<MatchingPreferenceConditionWeightRow> weights
) implements MemberBoardLifestyleQueryEvent.Details {
    public BoardLifestyleDto {
        lifestyles = List.copyOf(lifestyles);
        conditions = List.copyOf(conditions);
        weights = List.copyOf(weights);
    }
}
