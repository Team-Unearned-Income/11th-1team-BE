package org.example.knockin.meta.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.springframework.web.multipart.MultipartFile;

@Getter
public class ChatImageUploadEvent extends SynchronousQueryEvent<String> {
    private final MultipartFile file;

    public ChatImageUploadEvent(MultipartFile file) {
        this.file = file;
    }
}
