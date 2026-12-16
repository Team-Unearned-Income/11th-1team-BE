package org.example.knockin.life.repository.row;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.example.knockin.global.util.HasMemberId;
import org.example.knockin.life.entity.LifePatternType;

public record MatchingLifestyleRow(
        Long memberId,
        Long lifestyleId,
        Long lifePatternId,
        Long lifePatternInformationId,
        String name,
        String value,
        String description,
        LifePatternType type,
        String imageUrl,
        @JsonIgnore Long imageFileId
) implements HasMemberId {
    public MatchingLifestyleRow(Long memberId, Long lifestyleId, Long lifePatternId,
            Long lifePatternInformationId, String name, String value, String description,
            LifePatternType type, String imageUrl) {
        this(memberId, lifestyleId, lifePatternId, lifePatternInformationId, name, value,
                description, type, imageUrl, null);
    }
}
