package org.example.knockin.life.seed;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.LifeSeedDataService;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class LifeSeedDataListener {
    private final LifeSeedDataService seedDataService;

    @EventListener
    public void handle(SeedDataEvents.CreateLifePatterns event) {
        event.complete(seedDataService.createLifePatterns());
    }

    @EventListener
    public void handle(SeedDataEvents.CreateMemberLife event) {
        event.complete(seedDataService.createMemberLife(event.getMembers(), event.getPatterns(), event.getFileId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMemberLife event) {
        event.complete(seedDataService.createLoadMemberLife(event.getMemberIds()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadLifePatterns event) {
        event.complete(seedDataService.createLoadLifePatterns(event.getFileIds()));
    }
}
