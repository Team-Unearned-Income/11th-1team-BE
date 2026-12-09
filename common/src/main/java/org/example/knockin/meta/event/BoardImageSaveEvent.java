package org.example.knockin.meta.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.springframework.web.multipart.MultipartFile;

@Getter
public class BoardImageSaveEvent extends SynchronousQueryEvent<Long> {

    private final MultipartFile file;

    public BoardImageSaveEvent(MultipartFile file) {
        this.file = file;
    }
}
