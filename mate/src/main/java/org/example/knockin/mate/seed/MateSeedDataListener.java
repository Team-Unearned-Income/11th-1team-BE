package org.example.knockin.mate.seed;

import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.service.impl.MateSeedDataService;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class MateSeedDataListener {
    private final MateSeedDataService seedDataService;

    @EventListener
    public void handle(SeedDataEvents.CreateMatches event) {
        event.complete(seedDataService.createMatches(event.getMembers(), event.getChat()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMatches event) {
        event.complete(seedDataService.createLoadMatches(event.getMemberIds(), event.getSupportMemberId(), event.getChats()));
    }
}
