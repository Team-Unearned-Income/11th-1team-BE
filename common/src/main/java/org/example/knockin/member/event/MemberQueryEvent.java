package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

// 회원 존재 여부를 검증하고 식별자만 반환한다.
@Getter
public class MemberQueryEvent extends SynchronousQueryEvent<Long> {
    private final Long memberId;

    public MemberQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
