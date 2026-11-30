package org.example.knockin.meta.event;

import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.FileErrorCode;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.repository.FileRepository;
import org.example.knockin.meta.service.FileService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardFileEventListener {
    private final FileService fileService;
    private final FileRepository fileRepository;

    @EventListener
    public void handle(BoardImageSaveEvent event) {
        try {
            event.complete(fileService.save(event.getFile(), FileType.ROOMMATE_BOARD_IMAGE).getId());
        } catch (IOException e) {
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    @EventListener
    public void handle(BoardPresignedImageSaveEvent event) {
        event.complete(fileService.savePresigned(event.getFileKey(), event.getOriginalFilename(),
                event.getMemberId(), FileType.ROOMMATE_BOARD_IMAGE).getId());
    }

    @EventListener
    public void handle(FileSoftDeleteEvent event) {
        fileRepository.findById(event.getFileId())
                .orElseThrow(() -> new BusinessException(FileErrorCode.FILE_NOT_FOUND)).softDelete();
        event.complete(true);
    }
}
