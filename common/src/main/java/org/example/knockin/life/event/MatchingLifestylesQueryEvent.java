package org.example.knockin.life.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;

@Getter
public class MatchingLifestylesQueryEvent extends SynchronousQueryEvent<List<MatchingLifestyleRow>> {
    private final List<Long> memberIds;

    public MatchingLifestylesQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }
    @Getter
    public static final class ForScore extends SynchronousQueryEvent<List<MatchingLifestyleRow>> {
        private final List<Long> memberIds;

        public ForScore(List<Long> memberIds) {
            this.memberIds = List.copyOf(memberIds);
        }
    }

    @Getter
    public static final class Snapshot extends SynchronousQueryEvent<List<MatchingLifestyleRow>> {
        private final Long memberId;
        private final boolean requireDegree;

        public Snapshot(Long memberId, boolean requireDegree) {
            this.memberId = memberId;
            this.requireDegree = requireDegree;
        }
    }
}
