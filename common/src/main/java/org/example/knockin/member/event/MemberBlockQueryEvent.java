package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class MemberBlockQueryEvent extends SynchronousQueryEvent<Boolean> {
    private final Long firstMemberId;
    private final Long secondMemberId;

    public MemberBlockQueryEvent(Long firstMemberId, Long secondMemberId) {
        this.firstMemberId = firstMemberId;
        this.secondMemberId = secondMemberId;
    }
}
