package org.example.knockin.meta.event;

import java.io.IOException;
import java.util.stream.Collectors;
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
public class ChatFileEventListener {
    private final FileService fileService;
    private final FileRepository fileRepository;

    @EventListener
    public void handle(ChatImageUploadEvent event) {
        try {
            event.complete(fileService.save(event.getFile(), FileType.CHAT_ROOM_IMAGE).getSavedFileName());
        } catch (IOException e) {
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    @EventListener
    public void handle(ChatImageFileQueryEvent event) {
        event.complete(fileService.findBySavedFileNameAndType(event.getSavedFileName(), FileType.CHAT_ROOM_IMAGE).getId());
    }

    @EventListener
    public void handle(FileNamesQueryEvent event) {
        event.complete(fileRepository.findAllById(event.getFileIds()).stream()
                .filter(file -> file.getSavedFileName() != null)
                .collect(Collectors.toUnmodifiableMap(file -> file.getId(), file -> file.getSavedFileName())));
    }
}
