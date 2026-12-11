package org.example.knockin.meta.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.repository.RegionLookupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegionLookupService {
    private final RegionLookupRepository repository;

    public List<Long> findRegionIds(List<Long> ancestorIds, String keyword, boolean ignoreCase) {
        return repository.findRegionIds(ancestorIds, keyword, ignoreCase);
    }
}
