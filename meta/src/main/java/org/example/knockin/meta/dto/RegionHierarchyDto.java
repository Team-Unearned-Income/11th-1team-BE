package org.example.knockin.meta.dto;

import org.example.knockin.meta.event.RegionHierarchyQueryEvent;

public record RegionHierarchyDto(
        Long id,
        String name,
        String parentName,
        String grandParentName
) implements RegionHierarchyQueryEvent.Info {}
