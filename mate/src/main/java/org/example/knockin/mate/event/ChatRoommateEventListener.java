package org.example.knockin.mate.event;

import java.util.HashMap;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.service.impl.ChatRoommateQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatRoommateEventListener {
    private final ChatRoommateQueryService service;

    @EventListener
    public void handle(MemberHasRoommateQueryEvent event) {
        event.complete(service.hasRoommate(event.getMemberId()));
    }

    @EventListener
    public void handle(RoommateMemberIdsQueryEvent event) {
        event.complete(service.findRoommateMemberIds(event.getMemberIds()));
    }

    @EventListener
    public void handle(RoommateRequestsQueryEvent event) {
        event.complete(service.findRequests(event.getChatRoomId()));
    }

    @EventListener
    public void handle(CancelPendingRoommateRequestEvent event) {
        event.complete(service.cancelPendingRequest(event.getChatRoomId()));
    }

    @EventListener
    public void handle(ChatRoommateStatusesQueryEvent event) {
        event.complete(new HashMap<>(service.findStatuses(event.getChatRoomIds())));
    }
}
