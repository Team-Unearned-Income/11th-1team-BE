package org.example.knockin.meta.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.repository.RoomMetadataQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomMetadataQueryService {
    private final RoomMetadataQueryRepository repository;

    public java.util.Map<Long, org.example.knockin.meta.event.FileDetailsQueryEvent.Info> findFileDetails(java.util.List<Long> fileIds) {
        return repository.findFileDetails(fileIds);
    }

    public java.util.Map<Long, org.example.knockin.meta.event.RegionHierarchyQueryEvent.Info> findRegionHierarchy(java.util.List<Long> regionIds) {
        return repository.findRegionHierarchy(regionIds);
    }
}
