package org.example.knockin.life.service.impl;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.FileSavedNamesQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LifeFileImageQueryService {
    private final ApplicationEventPublisher eventPublisher;

    public Map<Long, String> findSavedNames(Collection<Long> fileIds, boolean includeDeleted) {
        List<Long> nonNullFileIds = fileIds.stream().filter(Objects::nonNull).distinct().toList();
        if (nonNullFileIds.isEmpty()) {
            return Map.of();
        }
        return new FileSavedNamesQueryEvent(nonNullFileIds, includeDeleted).publish(eventPublisher);
    }
}
