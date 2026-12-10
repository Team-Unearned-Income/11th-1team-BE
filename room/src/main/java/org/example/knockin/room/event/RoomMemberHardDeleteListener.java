package org.example.knockin.room.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.example.knockin.room.service.impl.RoomProfileServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RoomMemberHardDeleteListener {
    private final RoomProfileServiceImpl roomProfileService;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(MemberHardDeleteCleanupEvent.RoomProfiles event) {
        roomProfileService.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
