package org.example.knockin.board.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class MemberBoardIdsQueryEvent extends SynchronousQueryEvent<List<Long>> {
    private final List<Long> memberIds;

    public MemberBoardIdsQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }
}
