package org.example.knockin.meta.event;

import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.FileErrorCode;
import org.example.knockin.meta.service.FileService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FileUploadEventListener {
    private final FileService fileService;

    @EventListener
    public void handle(FileUploadEvent event) {
        try {
            event.complete(fileService.save(event.getFile(), event.getFileType()).getId());
        } catch (IOException e) {
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }
}
