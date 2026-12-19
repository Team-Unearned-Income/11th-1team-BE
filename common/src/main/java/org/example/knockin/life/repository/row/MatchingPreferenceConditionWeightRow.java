package org.example.knockin.life.repository.row;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.example.knockin.global.util.HasMemberId;

public record MatchingPreferenceConditionWeightRow(
        Long memberId,
        Long conditionWeightId,
        Long lifePatternId,
        String name,
        String imageUrl,
        @JsonIgnore Long imageFileId
) implements HasMemberId {
    public MatchingPreferenceConditionWeightRow(Long memberId, Long conditionWeightId,
            Long lifePatternId, String name, String imageUrl) {
        this(memberId, conditionWeightId, lifePatternId, name, imageUrl, null);
    }
}
