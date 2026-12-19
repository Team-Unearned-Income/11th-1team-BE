package org.example.knockin.meta.event;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class FileDetailsQueryEvent extends SynchronousQueryEvent<Map<Long, FileDetailsQueryEvent.Info>> {
    public interface Info {
        Long id();
        String savedFileName();
        Boolean deleted();
    }

    private final List<Long> fileIds;

    public FileDetailsQueryEvent(List<Long> fileIds) {
        this.fileIds = List.copyOf(fileIds);
    }
}
