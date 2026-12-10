package org.example.knockin.meta.service.impl;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.FileErrorCode;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.event.ChatImageFileQueryEvent;
import org.example.knockin.meta.event.ChatImageUploadEvent;
import org.example.knockin.meta.event.FileNamesQueryEvent;
import org.example.knockin.meta.repository.FileRepository;
import org.example.knockin.meta.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ChatFileService {
    private final FileService fileService;
    private final FileRepository fileRepository;

    public String saveChatImage(MultipartFile file) {
        try {
            return fileService.save(file, FileType.CHAT_ROOM_IMAGE).getSavedFileName();
        } catch (IOException e) {
            throw new BusinessException(FileErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    public Long findChatImageId(String savedFileName) {
        return fileService.findBySavedFileNameAndType(savedFileName, FileType.CHAT_ROOM_IMAGE).getId();
    }

    public Map<Long, String> findFileNames(List<Long> fileIds) {
        return fileRepository.findAllById(fileIds).stream()
                .filter(file -> file.getSavedFileName() != null)
                .collect(Collectors.toUnmodifiableMap(file -> file.getId(), file -> file.getSavedFileName()));
    }
}
