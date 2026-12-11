package org.example.knockin.meta.service.impl;

import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.FileErrorCode;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadApplicationService {
    private final FileService fileService;

    @Transactional
    public Long saveFile(MultipartFile file, FileType fileType) {
        try {
            return fileService.save(file, fileType).getId();
        } catch (IOException exception) {
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    @Transactional
    public Long saveProfileImage(MultipartFile file) {
        try {
            return fileService.save(file, FileType.USER_PROFILE_IMAGE).getId();
        } catch (IOException exception) {
            log.info("파일 저장에 실패하였습니다. {}", exception.toString());
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }
}
