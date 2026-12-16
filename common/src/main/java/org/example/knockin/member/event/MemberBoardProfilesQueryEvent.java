package org.example.knockin.member.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.repository.row.MemberBoardProfileRow;

@Getter
public class MemberBoardProfilesQueryEvent extends SynchronousQueryEvent<List<MemberBoardProfileRow>> {
    private final List<Long> memberIds;

    public MemberBoardProfilesQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }
}
