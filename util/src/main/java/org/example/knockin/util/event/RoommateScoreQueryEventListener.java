package org.example.knockin.util.event;

import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import java.util.Optional;
import org.example.knockin.util.dto.Compatibility;
import org.example.knockin.util.service.RoommateScoreService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RoommateScoreQueryEventListener {
    private final RoommateScoreService roommateScoreService;

    public RoommateScoreQueryEventListener(@Qualifier("javaRoommateScoreV2Service") RoommateScoreService roommateScoreService) {
        this.roommateScoreService = roommateScoreService;
    }

    @EventListener
    public void handle(RoommateCompatibilitiesQueryEvent event) {
        Map<Long, Compatibility> scores =
                roommateScoreService.calculateScores(event.getMemberId(), event.getOpponentIds());
        event.complete(scores == null ? Map.of() : Collections.unmodifiableMap(new HashMap<>(scores)));
    }

    @EventListener
    public void handle(RoommateCompatibilityQueryEvent event) {
        event.complete(Optional.ofNullable(roommateScoreService.calculateScore(event.getMemberId(), event.getOpponentId())));
    }

    @EventListener
    public void handle(SimpleRoommateScoresQueryEvent event) {
        event.complete(Map.copyOf(roommateScoreService.calculateSimpleScores(event.getMemberId(), event.getOpponentIds())));
    }

    @EventListener
    public void handle(SimpleRoommateScoreQueryEvent event) {
        event.complete(roommateScoreService.calculateSimpleScore(event.getMemberId(), event.getOpponentId()));
    }

    @EventListener
    public void handle(RoommateScoreQueryEvent event) {
        event.complete(roommateScoreService.calculateScore(event.getMemberId(), event.getOpponentId()).getTotalScore());
    }
}
