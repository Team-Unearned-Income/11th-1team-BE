package org.example.knockin.meta.service.impl;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.repository.FileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FileMetadataQueryService {
    private final FileRepository fileRepository;

    public Map<Long, String> findSavedNames(Collection<Long> fileIds, boolean includeDeleted) {
        if (fileIds == null || fileIds.isEmpty()) {
            return Map.of();
        }
        return fileRepository.findAllById(fileIds).stream()
                .filter(file -> includeDeleted || !file.getIsDeleted())
                .collect(Collectors.toMap(file -> file.getId(), file -> file.getSavedFileName()));
    }
}
