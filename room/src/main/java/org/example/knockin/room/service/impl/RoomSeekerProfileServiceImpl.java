package org.example.knockin.room.service.impl;

import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.room.repository.row.SeekerRegionSourceRow;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.room.repository.RoomSeekerProfileRepository;
import org.example.knockin.room.repository.row.MatchingSeekerProfileRow;
import org.example.knockin.room.repository.row.MatchingSeekerRegionRow;
import org.example.knockin.room.repository.row.MatchingSeekerRoomTypeRow;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoomSeekerProfileServiceImpl {
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    private final RoomSeekerProfileRepository roomSeekerProfileRepository;

    public List<MatchingSeekerProfileRow> findAllSeekerProfileByMemberIdIn(List<Long> memberIds) {
        return roomSeekerProfileRepository.findAllSeekerProfileByMemberIdIn(memberIds);
    }

    public List<MatchingSeekerRegionRow> findAllSeekerRegionByMemberIdIn(List<Long> memberIds) {
        List<SeekerRegionSourceRow> rows = roomSeekerProfileRepository.findRegionSourcesByMemberIds(memberIds);
        List<Long> ids = rows.stream().map(SeekerRegionSourceRow::regionId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        java.util.Map<Long, RegionHierarchyQueryEvent.Info> regions = ids.isEmpty() ? java.util.Map.of()
                : new RegionHierarchyQueryEvent(ids).publish(eventPublisher);
        return rows.stream().filter(row -> row.regionId() != null && regions.containsKey(row.regionId()))
                .map(row -> {
                    RegionHierarchyQueryEvent.Info region = regions.get(row.regionId());
                    return new MatchingSeekerRegionRow(row.memberId(), region.name(), region.parentName(), region.grandParentName());
                }).toList();
    }

    public List<MatchingSeekerRoomTypeRow> findAllSeekerRoomTypeByMemberIdIn(List<Long> memberIds) {
        return roomSeekerProfileRepository.findAllSeekerRoomTypeByMemberIdIn(memberIds);
    }
}
