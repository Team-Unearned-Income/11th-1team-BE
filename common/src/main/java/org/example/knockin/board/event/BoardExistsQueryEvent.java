package org.example.knockin.board.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class BoardExistsQueryEvent extends SynchronousQueryEvent<Long> {
    private final Long boardId;

    public BoardExistsQueryEvent(Long boardId) {
        this.boardId = boardId;
    }
}
