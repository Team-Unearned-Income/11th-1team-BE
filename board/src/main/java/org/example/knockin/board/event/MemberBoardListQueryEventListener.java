package org.example.knockin.board.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.board.service.RoommateBoardService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberBoardListQueryEventListener {
    private final RoommateBoardService roommateBoardService;

    @EventListener
    public void handle(MemberBoardListQueryEvent event) {
        event.complete(roommateBoardService.getMyBoardList(event.getPageable(), event.getMemberId()).getContent());
    }
}
