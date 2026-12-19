package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.MatchingPreferencesQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MatchingPreferencesQueryEventListener {
    private final MatchingPreferencesQueryService service;

    @EventListener
    public void handle(MatchingPreferencesQueryEvent.ForScore event) {
        event.complete(service.findForScore(event.getMemberId()));
    }

    @EventListener
    public void handle(MatchingPreferencesQueryEvent.Snapshot event) {
        event.complete(service.findSnapshot(event.getMemberId()));
    }

    @EventListener
    public void handle(MatchingPreferencesQueryEvent event) {
        event.complete(service.findByMemberIds(event.getMemberIds()));
    }
}
