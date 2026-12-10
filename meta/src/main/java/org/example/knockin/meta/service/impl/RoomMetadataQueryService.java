package org.example.knockin.meta.service.impl;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.meta.repository.RoomMetadataQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomMetadataQueryService {
    private final RoomMetadataQueryRepository repository;

    public Map<Long, FileDetailsQueryEvent.Info> findFileDetails(List<Long> fileIds) {
        return repository.findFileDetails(fileIds);
    }

    public Map<Long, RegionHierarchyQueryEvent.Info> findRegionHierarchy(List<Long> regionIds) {
        return repository.findRegionHierarchy(regionIds);
    }
}
