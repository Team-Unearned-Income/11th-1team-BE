package org.example.knockin.meta.repository;

import static org.example.knockin.meta.entity.QFile.file;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.entity.QRegion;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoomMetadataQueryRepository {
    private final JPAQueryFactory queryFactory;

    public Map<Long, FileDetailsQueryEvent.Info> findFileDetails(List<Long> fileIds) {
        if (fileIds.isEmpty()) {
            return Map.of();
        }
        return queryFactory.select(Projections.constructor(FileDetailsQueryEvent.Info.class,
                        file.id, file.savedFileName, file.isDeleted))
                .from(file).where(file.id.in(fileIds)).fetch().stream()
                .collect(Collectors.toUnmodifiableMap(FileDetailsQueryEvent.Info::id, row -> row));
    }

    public Map<Long, RegionHierarchyQueryEvent.Info> findRegionHierarchy(List<Long> regionIds) {
        if (regionIds.isEmpty()) {
            return Map.of();
        }
        QRegion region = new QRegion("metadataRegion");
        QRegion parent = new QRegion("metadataParentRegion");
        QRegion grandParent = new QRegion("metadataGrandParentRegion");
        return queryFactory.select(Projections.constructor(RegionHierarchyQueryEvent.Info.class,
                        region.id, region.name, parent.name, grandParent.name))
                .from(region).leftJoin(region.parent, parent).leftJoin(parent.parent, grandParent)
                .where(region.id.in(regionIds)).fetch().stream()
                .collect(Collectors.toUnmodifiableMap(RegionHierarchyQueryEvent.Info::id, row -> row));
    }
}
