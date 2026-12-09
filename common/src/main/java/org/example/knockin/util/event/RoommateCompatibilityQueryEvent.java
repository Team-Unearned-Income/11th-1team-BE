package org.example.knockin.util.event;

import java.util.Optional;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.util.dto.Compatibility;

@Getter
public class RoommateCompatibilityQueryEvent extends SynchronousQueryEvent<Optional<Compatibility>> {

    private final Long memberId;
    private final Long opponentId;

    public RoommateCompatibilityQueryEvent(Long memberId, Long opponentId) {
        this.memberId = memberId;
        this.opponentId = opponentId;
    }
}
