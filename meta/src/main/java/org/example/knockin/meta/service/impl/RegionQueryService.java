package org.example.knockin.meta.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MetaErrorCode;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.meta.service.impl.RegionServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegionQueryService {
    private final RegionServiceImpl regionService;

    @Transactional(readOnly = true)
    public Long findExistingRegionId(Long regionId) {
        return regionService.findById(regionId)
                .orElseThrow(() -> new BusinessException(MetaErrorCode.REGION_NOT_FOUND)).getId();
    }

    @Transactional(readOnly = true)
    public Optional<String> findFullName(Long regionId) {
        return regionService.findById(regionId).map(Region::fullName);
    }

    @Transactional(readOnly = true)
    public List<Long> findRegionIds(List<Long> regionIds) {
        return regionService.findByRegions(regionIds).stream().map(Region::getId).toList();
    }
}
