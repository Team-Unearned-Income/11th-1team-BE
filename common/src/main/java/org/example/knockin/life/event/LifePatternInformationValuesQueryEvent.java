package org.example.knockin.life.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.life.repository.row.LifePatternInformationValueRow;

@Getter
public class LifePatternInformationValuesQueryEvent extends SynchronousQueryEvent<List<LifePatternInformationValueRow>> {
    private final List<Long> lifePatternIds;

    public LifePatternInformationValuesQueryEvent(List<Long> lifePatternIds) {
        this.lifePatternIds = List.copyOf(lifePatternIds);
    }
}
