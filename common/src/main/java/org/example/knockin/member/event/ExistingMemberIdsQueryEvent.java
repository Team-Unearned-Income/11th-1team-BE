package org.example.knockin.member.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class ExistingMemberIdsQueryEvent extends SynchronousQueryEvent<List<Long>> {
    private final List<Long> memberIds;

    public ExistingMemberIdsQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }
}
