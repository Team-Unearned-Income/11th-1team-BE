package org.example.knockin.life.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import java.util.List;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;

@Getter
public class MatchingPreferencesQueryEvent extends SynchronousQueryEvent<MatchingPreferencesQueryEvent.Details> {
    public record Details(List<MatchingPreferenceConditionRow> conditions,
                          List<MatchingPreferenceConditionWeightRow> weights) {
        public Details {
            conditions = List.copyOf(conditions);
            weights = List.copyOf(weights);
        }
    }

    private final List<Long> memberIds;

    public MatchingPreferencesQueryEvent(List<Long> memberIds) {
        this.memberIds = List.copyOf(memberIds);
    }
    @Getter
    public static final class ForScore extends SynchronousQueryEvent<MatchingPreferencesQueryEvent.Details> {
        private final Long memberId;

        public ForScore(Long memberId) {
            this.memberId = memberId;
        }
    }

    @Getter
    public static final class Snapshot extends SynchronousQueryEvent<MatchingPreferencesQueryEvent.Details> {
        private final Long memberId;

        public Snapshot(Long memberId) {
            this.memberId = memberId;
        }
    }
}
