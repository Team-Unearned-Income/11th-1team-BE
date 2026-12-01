package org.example.knockin.util.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import java.util.List;
import java.util.Map;
import org.example.knockin.util.dto.Compatibility;

@Getter
public class RoommateCompatibilitiesQueryEvent extends SynchronousQueryEvent<Map<Long, Compatibility>> {
    private final Long memberId;
    private final List<Long> opponentIds;

    public RoommateCompatibilitiesQueryEvent(Long memberId, List<Long> opponentIds) {
        this.memberId = memberId;
        this.opponentIds = List.copyOf(opponentIds);
    }
}
