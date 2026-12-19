package org.example.knockin.util.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.util.service.impl.RoommateScoreQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoommateScoreQueryEventListener {
    private final RoommateScoreQueryService service;

    @EventListener
    public void handle(RoommateCompatibilitiesQueryEvent event) {
        event.complete(service.findCompatibilities(event.getMemberId(), event.getOpponentIds()));
    }

    @EventListener
    public void handle(RoommateCompatibilityQueryEvent event) {
        event.complete(service.findCompatibility(event.getMemberId(), event.getOpponentId()));
    }

    @EventListener
    public void handle(SimpleRoommateScoresQueryEvent event) {
        event.complete(service.findSimpleScores(event.getMemberId(), event.getOpponentIds()));
    }

    @EventListener
    public void handle(SimpleRoommateScoreQueryEvent event) {
        event.complete(service.findSimpleScore(event.getMemberId(), event.getOpponentId()));
    }

    @EventListener
    public void handle(RoommateScoreQueryEvent event) {
        event.complete(service.findTotalScore(event.getMemberId(), event.getOpponentId()));
    }
}
