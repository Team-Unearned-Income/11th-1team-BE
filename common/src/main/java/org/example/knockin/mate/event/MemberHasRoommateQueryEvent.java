package org.example.knockin.mate.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class MemberHasRoommateQueryEvent extends SynchronousQueryEvent<Boolean> {
    private final Long memberId;

    public MemberHasRoommateQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
