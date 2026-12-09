package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import java.util.List;
import org.example.knockin.member.repository.row.MemberWithNameRow;

@Getter
public class MemberNamesQueryEvent extends SynchronousQueryEvent<List<MemberWithNameRow>> {
    private final List<Long> memberIds;

    public MemberNamesQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }
}
