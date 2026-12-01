package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import java.util.List;

@Getter
public class MemberInterestsQueryEvent extends SynchronousQueryEvent<List<Long>> {
    private final Long senderId;
    private final List<Long> receiverIds;

    public MemberInterestsQueryEvent(Long senderId, List<Long> receiverIds) {
        this.senderId = senderId;
        this.receiverIds = List.copyOf(receiverIds);
    }
}
