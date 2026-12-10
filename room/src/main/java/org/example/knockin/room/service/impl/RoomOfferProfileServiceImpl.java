package org.example.knockin.room.service.impl;

import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.room.repository.row.OfferProfileSourceRow;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.room.repository.RoomOfferProfileRepository;
import org.example.knockin.room.repository.row.MatchingOfferProfileRow;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoomOfferProfileServiceImpl {
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    private final RoomOfferProfileRepository roomOfferProfileRepository;

    public List<MatchingOfferProfileRow> findAllOfferProfileByMemberIdIn(List<Long> memberIds) {
        List<OfferProfileSourceRow> rows = roomOfferProfileRepository.findOfferSourcesByMemberIds(memberIds);
        List<Long> ids = rows.stream().map(OfferProfileSourceRow::regionId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        java.util.Map<Long, RegionHierarchyQueryEvent.Info> regions = ids.isEmpty() ? java.util.Map.of()
                : new RegionHierarchyQueryEvent(ids).publish(eventPublisher);
        return rows.stream().filter(row -> row.regionId() != null && regions.containsKey(row.regionId()))
                .map(row -> {
                    RegionHierarchyQueryEvent.Info region = regions.get(row.regionId());
                    return new MatchingOfferProfileRow(row.memberId(), row.deposit(), row.monthlyRent(), region.name(), region.parentName(), region.grandParentName(), row.roomTypeName());
                }).toList();
    }
}
