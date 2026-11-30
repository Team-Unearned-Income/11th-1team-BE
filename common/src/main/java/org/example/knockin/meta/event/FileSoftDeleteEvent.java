package org.example.knockin.meta.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class FileSoftDeleteEvent extends SynchronousQueryEvent<Boolean> {

    private final Long fileId;

    public FileSoftDeleteEvent(Long fileId) {
        this.fileId = fileId;
    }
}
