package org.example.knockin.declaration.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class BoardReportsDeleteEvent extends SynchronousQueryEvent<Boolean> {

    private final List<Long> boardIds;

    public BoardReportsDeleteEvent(List<Long> boardIds) {
        this.boardIds = List.copyOf(boardIds);
    }
}
