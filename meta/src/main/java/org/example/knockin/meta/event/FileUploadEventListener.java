package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.service.impl.FileUploadApplicationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FileUploadEventListener {
    private final FileUploadApplicationService service;

    @EventListener
    public void handle(FileUploadEvent event) {
        event.complete(service.saveFile(event.getFile(), event.getFileType()));
    }
}
