package org.example.knockin.room.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.room.service.impl.MatchingRoomProfilesQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MatchingRoomProfilesQueryEventListener {
    private final MatchingRoomProfilesQueryService service;

    @EventListener
    public void handle(MatchingRoomProfilesQueryEvent event) {
        event.complete(service.findProfiles(event.getMemberIds(), event.getProfileTypes()));
    }
}
