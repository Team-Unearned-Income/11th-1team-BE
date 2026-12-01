package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import java.util.List;
import org.example.knockin.member.entity.MemberPrivacyType;

@Getter
public class MemberPrivacyChangeEvent extends SynchronousQueryEvent<Boolean> {
    private final List<Long> memberIds;
    private final MemberPrivacyType state;

    public MemberPrivacyChangeEvent(List<Long> memberIds, MemberPrivacyType state) {
        this.memberIds = List.copyOf(memberIds);
        this.state = state;
    }
}
