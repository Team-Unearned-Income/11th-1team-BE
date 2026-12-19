package org.example.knockin.verification.seed;

import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.service.impl.VerificationSeedDataService;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class VerificationSeedDataListener {
    private final VerificationSeedDataService seedDataService;

    @EventListener
    public void handle(SeedDataEvents.CreateVerifications event) {
        event.complete(seedDataService.createVerifications(event.getMembers()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadVerifications event) {
        event.complete(seedDataService.createLoadVerifications(event.getMemberIds()));
    }
}
