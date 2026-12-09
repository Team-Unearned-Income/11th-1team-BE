package org.example.knockin.util.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.entity.LifePatternType;
import org.example.knockin.util.service.LifePatternTypeScoreCalc;
import org.springframework.stereotype.Component;

import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.example.knockin.life.event.LifePatternInformationValuesQueryEvent;
import org.example.knockin.life.repository.row.LifePatternInformationValueRow;

@Component
@RequiredArgsConstructor
public class ScaleScoreCalc implements LifePatternTypeScoreCalc {
    private final ApplicationEventPublisher eventPublisher;
    private static final int TOTAL_POINT = 100;

    @Override
    public Integer calculateSimilarity(MatchingLifestyleRow source, MatchingLifestyleRow target) {
        List<LifePatternInformationValueRow> lifePatternInformations =
                new LifePatternInformationValuesQueryEvent(List.of(source.lifePatternId())).publish(eventPublisher);
        int min = lifePatternInformations.stream().mapToInt(item -> Integer.parseInt(item.value())).min().orElse(0);
        int max = lifePatternInformations.stream().mapToInt(item -> Integer.parseInt(item.value())).max().orElse(0);

        double lifePatternPartPoint = (double) TOTAL_POINT / (max - min);
        int diff = Math.abs(Integer.parseInt(source.value()) - Integer.parseInt(target.value()));

        return (int) (TOTAL_POINT - lifePatternPartPoint * diff);
    }

    @Override
    public LifePatternType supports() {
        return LifePatternType.SCALE;
    }
}
