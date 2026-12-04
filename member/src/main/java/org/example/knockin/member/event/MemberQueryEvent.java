package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.entity.Member;

// FIXME: result 타입을 DTO로
@Getter
public class MemberQueryEvent extends SynchronousQueryEvent<Member> {
    private final Long memberId;

    public MemberQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
