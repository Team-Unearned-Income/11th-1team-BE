package org.example.knockin.room.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.room.repository.RoomOfferProfileRepository;
import org.example.knockin.room.repository.row.MatchingOfferProfileRow;
import org.example.knockin.room.repository.row.OfferProfileSourceRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoomOfferProfileServiceImpl {
    private final ApplicationEventPublisher eventPublisher;

    private final RoomOfferProfileRepository roomOfferProfileRepository;

    public List<MatchingOfferProfileRow> findAllOfferProfileByMemberIdIn(List<Long> memberIds) {
        List<OfferProfileSourceRow> rows = roomOfferProfileRepository.findOfferSourcesByMemberIds(memberIds);
        List<Long> ids = rows.stream().map(OfferProfileSourceRow::regionId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, RegionHierarchyQueryEvent.Info> regions = ids.isEmpty() ? Map.of()
                : new RegionHierarchyQueryEvent(ids).publish(eventPublisher);
        return rows.stream().filter(row -> row.regionId() != null && regions.containsKey(row.regionId()))
                .map(row -> {
                    RegionHierarchyQueryEvent.Info region = regions.get(row.regionId());
                    return new MatchingOfferProfileRow(row.memberId(), row.deposit(), row.monthlyRent(), region.name(), region.parentName(), region.grandParentName(), row.roomTypeName());
                }).toList();
    }
}
