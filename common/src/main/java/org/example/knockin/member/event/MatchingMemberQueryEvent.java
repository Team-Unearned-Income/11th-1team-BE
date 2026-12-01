package org.example.knockin.member.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import java.util.Optional;
import org.example.knockin.member.repository.row.MatchingBasicInfoRow;

@Getter
public class MatchingMemberQueryEvent extends SynchronousQueryEvent<Optional<MatchingBasicInfoRow>> {
    private final Long memberId;

    public MatchingMemberQueryEvent(Long memberId) {
        this.memberId = memberId;
    }
}
