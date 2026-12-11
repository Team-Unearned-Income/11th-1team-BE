package org.example.knockin.meta.service.impl;

import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.FileErrorCode;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.event.BoardImageSaveEvent;
import org.example.knockin.meta.event.BoardPresignedImageSaveEvent;
import org.example.knockin.meta.event.FileSoftDeleteEvent;
import org.example.knockin.meta.repository.FileRepository;
import org.example.knockin.meta.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class BoardFileService {
    private final FileService fileService;
    private final FileRepository fileRepository;

    public Long saveBoardImage(MultipartFile file) {
        try {
            return fileService.save(file, FileType.ROOMMATE_BOARD_IMAGE).getId();
        } catch (IOException e) {
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    public Long savePresignedBoardImage(String fileKey, String originalFilename, Long memberId) {
        return fileService.savePresigned(fileKey, originalFilename,
                memberId, FileType.ROOMMATE_BOARD_IMAGE).getId();
    }

    @Transactional
    public Boolean softDeleteFile(Long fileId) {
        fileRepository.findById(fileId)
                .orElseThrow(() -> new BusinessException(FileErrorCode.FILE_NOT_FOUND)).softDelete();
        return true;
    }
}
