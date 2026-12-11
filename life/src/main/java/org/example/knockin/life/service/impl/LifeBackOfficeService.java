package org.example.knockin.life.service.impl;

import org.example.knockin.life.dto.BoLifeStylePatternDetailDto;
import org.example.knockin.life.dto.BoLifeStylePatternListDto;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.dto.BoLifeStylePatternDto;
import org.example.knockin.life.service.impl.LifeStyleServiceImpl;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.event.FileUploadEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class LifeBackOfficeService {
    private final LifeStyleServiceImpl lifeStyleService;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public BoLifeStylePatternDto.Response saveLifeStylePattern(BoLifeStylePatternDto.Request request, MultipartFile file) {
        Long lifePatternId = lifeStyleService.saveLifePatternLogic(request);

        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            lifeStyleService.saveLifePatternFile(lifePatternId, fileId);
        }

        return BoLifeStylePatternDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoLifeStylePatternListDto.Response findLifeStylePatternList(Pageable pageable) {
        return lifeStyleService.findLifeStylePatternList(pageable);
    }

    public Optional<BoLifeStylePatternDetailDto.Response> findLifeStylePattern(Long patternId) {
        return Optional.ofNullable(lifeStyleService.findLifeStylePattern(patternId));
    }

    @Transactional
    public BoLifeStylePatternDto.Response modifyLifeStylePattern(BoLifeStylePatternDto.Request request, Long patternId, MultipartFile file) {
        lifeStyleService.modifyLifePattern(request, patternId);

        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            boolean fileExists = lifeStyleService.existsByLifePatternId(patternId);
            if (fileExists) {
                lifeStyleService.modifyLifePatternFile(patternId, fileId);
            } else {
                lifeStyleService.saveLifePatternFile(patternId, fileId);
            }
        }

        return BoLifeStylePatternDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoLifeStylePatternDto.Response deleteLifeStylePattern(Long patternId) {
        lifeStyleService.deleteLifePattern(patternId);
        return BoLifeStylePatternDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }
}
