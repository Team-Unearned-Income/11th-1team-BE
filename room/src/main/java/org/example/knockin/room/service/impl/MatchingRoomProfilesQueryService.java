package org.example.knockin.room.service.impl;

import org.example.knockin.room.dto.MatchingRoomProfilesDto;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.example.knockin.room.entity.RoomProfileType;

import org.example.knockin.room.repository.row.MatchingOfferProfileRow;
import org.example.knockin.room.repository.row.MatchingSeekerProfileRow;
import org.example.knockin.room.repository.row.MatchingSeekerRegionRow;
import org.example.knockin.room.repository.row.MatchingSeekerRoomTypeRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MatchingRoomProfilesQueryService {
    private final RoomOfferProfileServiceImpl roomOfferProfileService;
    private final RoomSeekerProfileServiceImpl roomSeekerProfileService;

    @Transactional(readOnly = true)
    public MatchingRoomProfilesDto findProfiles(List<Long> memberIds, Set<RoomProfileType> profileTypes) {
        List<MatchingOfferProfileRow> offers = List.of();
        List<MatchingSeekerProfileRow> seekers = List.of();
        List<MatchingSeekerRegionRow> regions = List.of();
        List<MatchingSeekerRoomTypeRow> roomTypes = List.of();

        if (profileTypes.contains(RoomProfileType.OFFER)) {
            offers = roomOfferProfileService.findAllOfferProfileByMemberIdIn(memberIds);
        }
        if (profileTypes.contains(RoomProfileType.SEEKER)) {
            seekers = roomSeekerProfileService.findAllSeekerProfileByMemberIdIn(memberIds);
            regions = roomSeekerProfileService.findAllSeekerRegionByMemberIdIn(memberIds);
            roomTypes = roomSeekerProfileService.findAllSeekerRoomTypeByMemberIdIn(memberIds);
        }

        return new MatchingRoomProfilesDto(offers, seekers, regions, roomTypes);
    }
}
