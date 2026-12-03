package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
@RequiredArgsConstructor
public class OnboardingRegionIdsQueryEvent extends SynchronousQueryEvent<List<Long>> {
    private final List<Long> regionIds;
}
