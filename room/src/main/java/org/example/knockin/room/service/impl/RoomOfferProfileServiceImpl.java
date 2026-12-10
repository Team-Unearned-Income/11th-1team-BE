package org.example.knockin.room.service.impl;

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
        var rows = roomOfferProfileRepository.findOfferSourcesByMemberIds(memberIds);
        List<Long> ids = rows.stream().map(org.example.knockin.room.repository.row.OfferProfileSourceRow::regionId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        java.util.Map<Long, org.example.knockin.meta.event.RegionHierarchyQueryEvent.Info> regions = ids.isEmpty() ? java.util.Map.of()
                : new org.example.knockin.meta.event.RegionHierarchyQueryEvent(ids).publish(eventPublisher);
        return rows.stream().filter(row -> row.regionId() != null && regions.containsKey(row.regionId()))
                .map(row -> {
                    var region = regions.get(row.regionId());
                    return new MatchingOfferProfileRow(row.memberId(), row.deposit(), row.monthlyRent(), region.name(), region.parentName(), region.grandParentName(), row.roomTypeName());
                }).toList();
    }
}
