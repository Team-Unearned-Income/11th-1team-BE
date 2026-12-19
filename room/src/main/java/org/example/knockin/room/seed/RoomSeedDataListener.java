package org.example.knockin.room.seed;

import lombok.RequiredArgsConstructor;
import org.example.knockin.room.service.impl.RoomSeedDataService;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class RoomSeedDataListener {
    private final RoomSeedDataService seedDataService;

    @EventListener
    public void handle(SeedDataEvents.CreateRoomTypes event) {
        event.complete(seedDataService.createRoomTypes(event.getFiles()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateRoomProfiles event) {
        event.complete(seedDataService.createRoomProfiles(event.getMembers(), event.getSeoulId(), event.getRoomTypeId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadRoomProfiles event) {
        event.complete(seedDataService.createLoadRoomProfiles(event.getMembers(), event.getRegionIds(), event.getRoomTypeIds()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadRoomTypes event) {
        event.complete(seedDataService.createLoadRoomTypes(event.getFileIds()));
    }
}
