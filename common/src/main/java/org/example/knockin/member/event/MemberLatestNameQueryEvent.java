package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class MemberLatestNameQueryEvent extends SynchronousQueryEvent<String> {
    private final Long memberId;

    public MemberLatestNameQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
