package org.example.knockin.meta.event;

import static org.example.knockin.meta.entity.QFile.file;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.entity.QRegion;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoomMetadataQueryEventListener {
    private final JPAQueryFactory queryFactory;

    @EventListener
    public void handle(FileDetailsQueryEvent event) {
        if (event.getFileIds().isEmpty()) {
            event.complete(Map.of());
            return;
        }
        event.complete(queryFactory.select(Projections.constructor(FileDetailsQueryEvent.Info.class,
                        file.id, file.savedFileName, file.isDeleted))
                .from(file).where(file.id.in(event.getFileIds())).fetch().stream()
                .collect(Collectors.toUnmodifiableMap(FileDetailsQueryEvent.Info::id, row -> row)));
    }

    @EventListener
    public void handle(RegionHierarchyQueryEvent event) {
        if (event.getRegionIds().isEmpty()) {
            event.complete(Map.of());
            return;
        }
        QRegion region = new QRegion("metadataRegion");
        QRegion parent = new QRegion("metadataParentRegion");
        QRegion grandParent = new QRegion("metadataGrandParentRegion");
        event.complete(queryFactory.select(Projections.constructor(RegionHierarchyQueryEvent.Info.class,
                        region.id, region.name, parent.name, grandParent.name))
                .from(region).leftJoin(region.parent, parent).leftJoin(parent.parent, grandParent)
                .where(region.id.in(event.getRegionIds())).fetch().stream()
                .collect(Collectors.toUnmodifiableMap(RegionHierarchyQueryEvent.Info::id, row -> row)));
    }
}
