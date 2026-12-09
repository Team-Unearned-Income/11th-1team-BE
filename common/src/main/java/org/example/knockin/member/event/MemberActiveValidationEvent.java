package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class MemberActiveValidationEvent extends SynchronousQueryEvent<Boolean> {
    private final Long memberId;

    public MemberActiveValidationEvent(Long memberId) {
        this.memberId = memberId;
    }
}
