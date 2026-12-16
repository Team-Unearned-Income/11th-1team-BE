package org.example.knockin.meta.event;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
@RequiredArgsConstructor
public final class FileSavedNamesQueryEvent extends SynchronousQueryEvent<Map<Long, String>> {
    private final List<Long> fileIds;
    private final boolean includeDeleted;

    public FileSavedNamesQueryEvent(List<Long> fileIds) {
        this(fileIds, false);
    }
}
