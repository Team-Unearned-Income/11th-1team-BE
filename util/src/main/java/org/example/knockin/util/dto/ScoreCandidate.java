package org.example.knockin.util.dto;

import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;
import org.jspecify.annotations.Nullable;

public record ScoreCandidate(
        MatchingLifestyleRow lifePatternInformationLog,
        @Nullable MatchingPreferenceConditionRow preferenceConditionLog,
        @Nullable MatchingPreferenceConditionWeightRow preferenceConditionWeightLog,
        Integer score
) {
}
