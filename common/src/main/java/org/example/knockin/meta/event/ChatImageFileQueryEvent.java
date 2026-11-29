package org.example.knockin.meta.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class ChatImageFileQueryEvent extends SynchronousQueryEvent<Long> {
    private final String savedFileName;

    public ChatImageFileQueryEvent(String savedFileName) {
        this.savedFileName = savedFileName;
    }
}
