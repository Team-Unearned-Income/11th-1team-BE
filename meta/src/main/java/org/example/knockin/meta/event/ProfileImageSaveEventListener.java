package org.example.knockin.meta.event;

import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.FileErrorCode;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.service.FileService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProfileImageSaveEventListener {
    private final FileService fileService;

    @EventListener
    public void handle(ProfileImageSaveEvent event) {
        try {
            event.complete(fileService.save(event.getFile(), FileType.USER_PROFILE_IMAGE).getId());
        } catch (IOException e) {
            log.info("파일 저장에 실패하였습니다. {}", e.toString());
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }
}
