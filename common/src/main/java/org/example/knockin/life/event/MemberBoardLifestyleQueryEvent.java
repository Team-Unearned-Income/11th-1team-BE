package org.example.knockin.life.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;

@Getter
public class MemberBoardLifestyleQueryEvent extends SynchronousQueryEvent<MemberBoardLifestyleQueryEvent.Details> {
    public record Details(List<MatchingLifestyleRow> lifestyles,
                          List<MatchingPreferenceConditionRow> conditions,
                          List<MatchingPreferenceConditionWeightRow> weights) {
        public Details {
            lifestyles = List.copyOf(lifestyles);
            conditions = List.copyOf(conditions);
            weights = List.copyOf(weights);
        }
    }
    private final Long memberId;
    private final boolean editForm;

    public MemberBoardLifestyleQueryEvent(Long memberId, boolean editForm) {
        this.memberId = memberId;
        this.editForm = editForm;
    }
}
