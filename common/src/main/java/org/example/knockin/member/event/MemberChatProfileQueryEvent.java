package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;

@Getter
public class MemberChatProfileQueryEvent extends SynchronousQueryEvent<ChattingRoomBasicInfoRow> {
    private final Long memberId;

    public MemberChatProfileQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
