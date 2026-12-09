package org.example.knockin.board.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.board.service.RoommateBoardService;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardMemberHardDeleteListener {
    private final RoommateBoardService roommateBoardService;

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.Boards event) {
        roommateBoardService.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
