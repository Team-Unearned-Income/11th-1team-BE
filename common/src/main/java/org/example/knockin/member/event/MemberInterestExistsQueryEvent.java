package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class MemberInterestExistsQueryEvent extends SynchronousQueryEvent<Boolean> {
    private final Long senderId;
    private final Long receiverId;

    public MemberInterestExistsQueryEvent(Long senderId, Long receiverId) {
        this.senderId = senderId;
        this.receiverId = receiverId;
    }
}
