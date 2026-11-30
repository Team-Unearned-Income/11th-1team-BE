package org.example.knockin.life.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class MemberLifeLogDegreeIdsQueryEvent extends SynchronousQueryEvent<List<Long>> {
    private final Long memberId;

    public MemberLifeLogDegreeIdsQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
