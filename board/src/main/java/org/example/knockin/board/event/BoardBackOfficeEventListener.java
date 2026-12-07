package org.example.knockin.board.event;

import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoBoardDeleteDto;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.board.service.impl.RoommateBoardServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardBackOfficeEventListener {
    private final RoommateBoardServiceImpl roommateBoardService;

    @EventListener
    public void handle(BoardBackOfficeEvents.FindBoardList event) {
        event.complete(BoBoardListDto.Response.builder()
                .boardInfoList(roommateBoardService.findBackOfficeBoardList(event.getPageable(), event.getRequest())).build());
    }

    @EventListener
    public void handle(BoardBackOfficeEvents.FindBoard event) {
        event.complete(Optional.ofNullable(roommateBoardService.findBackOffcieBoard(event.getId())));
    }

    @EventListener
    public void handle(BoardBackOfficeEvents.DeleteBoard event) {
        roommateBoardService.deleteBackOfficeBoard(event.getId(), event.getRequest().getRejectReason());
        event.complete(BoBoardDeleteDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(BoardBackOfficeEvents.RecoverDeleteBoard event) {
        roommateBoardService.recoverDeleteBoard(event.getId());
        event.complete(BoBoardDeleteDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }
}
