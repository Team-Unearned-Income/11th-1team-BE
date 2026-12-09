package org.example.knockin.util.service;

import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.entity.LifePatternType;

public interface LifePatternTypeScoreCalc {
    Integer calculateSimilarity(MatchingLifestyleRow source, MatchingLifestyleRow target);
    LifePatternType supports();
}
