package org.example.knockin.board.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.board.service.impl.BoardBackOfficeService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardBackOfficeEventListener {
    private final BoardBackOfficeService service;

    @EventListener
    public void handle(BoardBackOfficeEvents.FindBoardList event) {
        event.complete(service.findBoardList(event.getPageable(), event.getRequest()));
    }

    @EventListener
    public void handle(BoardBackOfficeEvents.FindBoard event) {
        event.complete(service.findBoard(event.getId()));
    }

    @EventListener
    public void handle(BoardBackOfficeEvents.DeleteBoard event) {
        event.complete(service.deleteBoard(event.getId(), event.getRequest()));
    }

    @EventListener
    public void handle(BoardBackOfficeEvents.RecoverDeleteBoard event) {
        event.complete(service.recoverDeleteBoard(event.getId()));
    }
}
