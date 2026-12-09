package org.example.knockin.meta.event;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class FileNamesQueryEvent extends SynchronousQueryEvent<Map<Long, String>> {
    private final List<Long> fileIds;

    public FileNamesQueryEvent(List<Long> fileIds) {
        this.fileIds = List.copyOf(fileIds);
    }
}
