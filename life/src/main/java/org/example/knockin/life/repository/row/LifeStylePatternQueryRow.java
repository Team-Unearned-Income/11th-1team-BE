package org.example.knockin.life.repository.row;

import org.example.knockin.life.entity.LifePatternType;

public record LifeStylePatternQueryRow(
        Long id,
        String name,
        String lifePatternDescription,
        String preferenceDescription,
        Integer sort,
        LifePatternType type,
        Long imageFileId,
        Long detailId,
        String detailValue,
        String detailDescription
) {
}
