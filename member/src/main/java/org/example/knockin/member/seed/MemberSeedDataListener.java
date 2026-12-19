package org.example.knockin.member.seed;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.service.impl.MemberSeedDataService;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class MemberSeedDataListener {
    private final MemberSeedDataService seedDataService;

    @EventListener
    public void handle(SeedDataEvents.CreateMembers event) {
        event.complete(seedDataService.createMembers(event.getProfileFileId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMembers event) {
        event.complete(seedDataService.createLoadMembers(event.getRecordCount(), event.getSupportMemberId(), event.getProfileFileId()));
    }
}
