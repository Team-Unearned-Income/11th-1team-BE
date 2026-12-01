package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.entity.Member;

@Getter
public class MemberLatestNameQueryEvent extends SynchronousQueryEvent<String> {
    private final Member member;

    public MemberLatestNameQueryEvent(Member member) {
        this.member = member;
    }
}
