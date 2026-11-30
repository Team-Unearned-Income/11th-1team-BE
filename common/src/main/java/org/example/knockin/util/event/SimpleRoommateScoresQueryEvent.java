package org.example.knockin.util.event;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class SimpleRoommateScoresQueryEvent extends SynchronousQueryEvent<Map<Long, Integer>> {
    private final Long memberId;
    private final List<Long> opponentIds;

    public SimpleRoommateScoresQueryEvent(Long memberId, List<Long> opponentIds) {
        this.memberId = memberId;
        this.opponentIds = List.copyOf(opponentIds);
    }
}
