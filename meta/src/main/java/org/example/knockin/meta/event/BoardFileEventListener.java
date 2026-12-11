package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.service.impl.BoardFileService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardFileEventListener {
    private final BoardFileService service;

    @EventListener
    public void handle(BoardImageSaveEvent event) {
        event.complete(service.saveBoardImage(event.getFile()));
    }

    @EventListener
    public void handle(BoardPresignedImageSaveEvent event) {
        event.complete(service.savePresignedBoardImage(event.getFileKey(), event.getOriginalFilename(), event.getMemberId()));
    }

    @EventListener
    public void handle(FileSoftDeleteEvent event) {
        event.complete(service.softDeleteFile(event.getFileId()));
    }
}
