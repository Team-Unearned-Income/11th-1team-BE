package org.example.knockin.life.event;

import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.dto.BoLifeStylePatternDto;
import org.example.knockin.life.service.impl.LifeStyleServiceImpl;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.event.FileUploadEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
public class LifeBackOfficeEventListener {
    private final LifeStyleServiceImpl lifeStyleService;
    private final ApplicationEventPublisher publisher;

    @EventListener
    public void handle(LifeBackOfficeEvents.SaveLifeStylePattern event) {
        MultipartFile file = event.getFile();
        Long lifePatternId = lifeStyleService.saveLifePatternLogic(event.getRequest());

        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            lifeStyleService.saveLifePatternFile(lifePatternId, fileId);
        }

        event.complete(BoLifeStylePatternDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(LifeBackOfficeEvents.FindLifeStylePatternList event) {
        event.complete(lifeStyleService.findLifeStylePatternList(event.getPageable()));
    }

    @EventListener
    public void handle(LifeBackOfficeEvents.FindLifeStylePattern event) {
        event.complete(Optional.ofNullable(lifeStyleService.findLifeStylePattern(event.getPatternId())));
    }

    @EventListener
    public void handle(LifeBackOfficeEvents.ModifyLifeStylePattern event) {
        Long patternId = event.getPatternId();
        MultipartFile file = event.getFile();
        lifeStyleService.modifyLifePattern(event.getRequest(), patternId);

        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            boolean fileExists = lifeStyleService.existsByLifePatternId(patternId);
            if (fileExists) {
                lifeStyleService.modifyLifePatternFile(patternId, fileId);
            } else {
                lifeStyleService.saveLifePatternFile(patternId, fileId);
            }
        }

        event.complete(BoLifeStylePatternDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(LifeBackOfficeEvents.DeleteLifeStylePattern event) {
        lifeStyleService.deleteLifePattern(event.getPatternId());
        event.complete(BoLifeStylePatternDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }
}
