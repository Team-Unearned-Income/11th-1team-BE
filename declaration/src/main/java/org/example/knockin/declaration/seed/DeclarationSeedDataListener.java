package org.example.knockin.declaration.seed;

import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.service.impl.DeclarationSeedDataService;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class DeclarationSeedDataListener {
    private final DeclarationSeedDataService seedDataService;

    @EventListener
    public void handle(SeedDataEvents.CreateDeclarations event) {
        event.complete(seedDataService.createDeclarations(event.getMembers(), event.getBoards()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadDeclarations event) {
        event.complete(seedDataService.createLoadDeclarations(event.getMemberIds(), event.getBoardIds(), event.getSupportMemberId()));
    }
}
