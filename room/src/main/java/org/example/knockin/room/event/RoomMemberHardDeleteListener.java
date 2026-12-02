package org.example.knockin.room.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.example.knockin.room.repository.RoomProfileRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RoomMemberHardDeleteListener {
    private final RoomProfileRepository roomProfileRepository;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(MemberHardDeleteCleanupEvent.RoomProfiles event) {
        roomProfileRepository.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
