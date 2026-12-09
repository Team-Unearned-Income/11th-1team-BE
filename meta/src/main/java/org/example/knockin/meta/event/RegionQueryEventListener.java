package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MetaErrorCode;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.meta.service.impl.RegionServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RegionQueryEventListener {
    private final RegionServiceImpl regionService;

    @EventListener
    public void handle(RegionExistsQueryEvent event) {
        event.complete(regionService.findById(event.getRegionId())
                .orElseThrow(() -> new BusinessException(MetaErrorCode.REGION_NOT_FOUND)).getId());
    }

    @EventListener
    @Transactional(readOnly = true)
    public void handle(RegionFullNameQueryEvent event) {
        event.complete(regionService.findById(event.getRegionId()).map(Region::fullName));
    }

    @EventListener
    public void handle(OnboardingRegionIdsQueryEvent event) {
        event.complete(regionService.findByRegions(event.getRegionIds()).stream().map(Region::getId).toList());
    }
}
