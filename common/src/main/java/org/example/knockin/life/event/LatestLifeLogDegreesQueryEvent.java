package org.example.knockin.life.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class LatestLifeLogDegreesQueryEvent extends SynchronousQueryEvent<LatestLifeLogDegreesQueryEvent.Degrees> {
    public interface Degrees {
        Long lifestyle();
        Long preference();
        Long weight();
    }

    private final Long memberId;

    public LatestLifeLogDegreesQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
