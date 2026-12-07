package org.example.knockin.util.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.entity.LifePatternType;
import org.example.knockin.util.service.LifePatternTypeScoreCalc;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class SingleChoiceScoreCalc implements LifePatternTypeScoreCalc {
    @Override
    public LifePatternType supports() {
        return LifePatternType.SINGLE_CHOICE;
    }

    @Override
    public Integer calculateSimilarity(MatchingLifestyleRow source, MatchingLifestyleRow target) {
        return Objects.equals(source.value(), target.value()) ? 100 : 0;
    }
}
