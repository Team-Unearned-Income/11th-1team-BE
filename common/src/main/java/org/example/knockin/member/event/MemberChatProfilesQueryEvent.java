package org.example.knockin.member.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;

@Getter
public class MemberChatProfilesQueryEvent extends SynchronousQueryEvent<List<ChattingRoomBasicInfoRow>> {
    private final List<Long> memberIds;

    public MemberChatProfilesQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }
}
