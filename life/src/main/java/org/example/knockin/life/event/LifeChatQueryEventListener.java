package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.LifeChatQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LifeChatQueryEventListener {
    private final LifeChatQueryService service;

    @EventListener
    public void handle(MatchingLifestylesQueryEvent.ForScore event) {
        event.complete(service.findForScore(event.getMemberIds()));
    }

    @EventListener
    public void handle(MatchingLifestylesQueryEvent.Snapshot event) {
        event.complete(service.findSnapshot(event.getMemberId(), event.isRequireDegree()));
    }

    @EventListener
    public void handle(LifePatternInformationValuesQueryEvent event) {
        event.complete(service.findInformationValues(event.getLifePatternIds()));
    }

    @EventListener
    public void handle(MatchingLifestylesQueryEvent event) {
        event.complete(service.findMatchingRows(event.getMemberIds()));
    }

    @EventListener
    public void handle(LatestLifeLogDegreesQueryEvent event) {
        event.complete(service.findLatestDegrees(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberLifeLogDegreeIdsQueryEvent event) {
        event.complete(service.findDegreeIds(event.getMemberId()));
    }
}
