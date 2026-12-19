package org.example.knockin.room.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.room.service.impl.MemberRoomProfileQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberRoomProfileQueryEventListener {
    private final MemberRoomProfileQueryService service;

    @EventListener
    public void handle(MemberRoomProfileQueryEvent event) {
        event.complete(service.findByMemberId(event.getMemberId()));
    }

    @EventListener
    public void handle(RoomProfileIdsQueryEvent event) {
        event.complete(service.findProfileIds(event.getMemberIds()));
    }
}
