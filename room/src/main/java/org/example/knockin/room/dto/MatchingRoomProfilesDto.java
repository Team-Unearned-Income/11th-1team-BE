package org.example.knockin.room.dto;

import java.util.List;
import org.example.knockin.room.event.MatchingRoomProfilesQueryEvent;
import org.example.knockin.room.repository.row.MatchingOfferProfileRow;
import org.example.knockin.room.repository.row.MatchingSeekerProfileRow;
import org.example.knockin.room.repository.row.MatchingSeekerRegionRow;
import org.example.knockin.room.repository.row.MatchingSeekerRoomTypeRow;

public record MatchingRoomProfilesDto(
        List<MatchingOfferProfileRow> offers,
        List<MatchingSeekerProfileRow> seekers,
        List<MatchingSeekerRegionRow> regions,
        List<MatchingSeekerRoomTypeRow> roomTypes
) implements MatchingRoomProfilesQueryEvent.Result {
    public MatchingRoomProfilesDto {
        offers = List.copyOf(offers);
        seekers = List.copyOf(seekers);
        regions = List.copyOf(regions);
        roomTypes = List.copyOf(roomTypes);
    }
}
