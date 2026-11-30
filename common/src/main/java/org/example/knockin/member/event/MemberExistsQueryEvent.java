package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class MemberExistsQueryEvent extends SynchronousQueryEvent<Long> {
    private final Long memberId;

    public MemberExistsQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
