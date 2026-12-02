package org.example.knockin.room.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.room.service.impl.RoomProfileOnboardingService;
import org.example.knockin.room.service.impl.RoomProfileServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberRoomProfileEventListener {
    private final RoomProfileOnboardingService roomProfileOnboardingService;
    private final RoomProfileServiceImpl roomProfileService;

    @EventListener
    public void handle(MemberRoomProfileEvent.Save event) {
        event.complete(roomProfileOnboardingService.saveRoomInfo(event.getRequest(), event.getMemberId()) != null);
    }

    @EventListener
    public void handle(MemberRoomProfileEvent.Modify event) {
        roomProfileOnboardingService.modifyRoomInfo(event.getRequest(), event.getMemberId());
        event.complete(true);
    }

    @EventListener
    public void handle(MemberRoomProfileEvent.Exists event) {
        event.complete(roomProfileService.isExistRoomProfileByMemberId(event.getMemberId()));
    }
}
