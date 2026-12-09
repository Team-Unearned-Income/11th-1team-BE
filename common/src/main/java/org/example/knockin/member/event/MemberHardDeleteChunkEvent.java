package org.example.knockin.member.event;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public final class MemberHardDeleteChunkEvent extends SynchronousQueryEvent<Boolean> {
    private final List<Long> memberIds;
    private final LocalDateTime cutoff;

    public MemberHardDeleteChunkEvent(List<? extends Long> memberIds, LocalDateTime cutoff) {
        this.memberIds = List.copyOf(memberIds);
        this.cutoff = cutoff;
    }
}
