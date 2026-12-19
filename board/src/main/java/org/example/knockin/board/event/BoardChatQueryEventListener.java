package org.example.knockin.board.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.board.service.RoommateBoardService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardChatQueryEventListener {
    private final RoommateBoardService roommateBoardService;

    @EventListener
    public void handle(BoardExistsQueryEvent event) {
        event.complete(roommateBoardService.findExistingBoardId(event.getBoardId()));
    }

    @EventListener
    public void handle(MemberBoardIdsQueryEvent event) {
        event.complete(roommateBoardService.findBoardIdsByMemberIds(event.getMemberIds()));
    }
}
