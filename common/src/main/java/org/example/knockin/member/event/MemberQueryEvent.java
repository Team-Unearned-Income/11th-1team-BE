package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.entity.Member;

@Getter
public class MemberQueryEvent extends SynchronousQueryEvent<Member> {
    private final Long memberId;

    public MemberQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
