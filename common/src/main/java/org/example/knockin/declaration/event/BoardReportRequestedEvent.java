package org.example.knockin.declaration.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class BoardReportRequestedEvent extends SynchronousQueryEvent<Boolean> {

    private final Long boardId;
    private final Long memberId;
    private final String reason;

    public BoardReportRequestedEvent(Long boardId, Long memberId, String reason) {
        this.boardId = boardId;
        this.memberId = memberId;
        this.reason = reason;
    }
}
