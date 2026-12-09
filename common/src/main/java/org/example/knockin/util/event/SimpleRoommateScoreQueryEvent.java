package org.example.knockin.util.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class SimpleRoommateScoreQueryEvent extends SynchronousQueryEvent<Integer> {
    private final Long memberId;
    private final Long opponentId;

    public SimpleRoommateScoreQueryEvent(Long memberId, Long opponentId) {
        this.memberId = memberId;
        this.opponentId = opponentId;
    }
}
