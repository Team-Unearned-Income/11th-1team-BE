package org.example.knockin.meta.seed;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.service.impl.MetaSeedDataService;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class MetaSeedDataListener {
    private final MetaSeedDataService seedDataService;

    @EventListener
    public void handle(SeedDataEvents.CreateMetadata event) {
        event.complete(seedDataService.createMetadata());
    }

    @EventListener
    public void handle(SeedDataEvents.CreateMemberMetadata event) {
        event.complete(seedDataService.createMemberMetadata(event.getMembers()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMemberMetadata event) {
        event.complete(seedDataService.createLoadMemberMetadata(event.getMemberIds(), event.getAdminId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMetadata event) {
        event.complete(seedDataService.createLoadMetadata(event.getRecordCount()));
    }
}
