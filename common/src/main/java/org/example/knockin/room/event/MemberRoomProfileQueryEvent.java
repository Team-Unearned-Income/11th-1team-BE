package org.example.knockin.room.event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.room.entity.RoomProfileType;

@Getter
public final class MemberRoomProfileQueryEvent extends SynchronousQueryEvent<Optional<MemberRoomProfileQueryEvent.Details>> {
    private final Long memberId;

    public MemberRoomProfileQueryEvent(Long memberId) {
        this.memberId = memberId;
    }

    public record Details(
            RoomProfileType type,
            LocalDateTime comeEnableAt,
            Integer deposit,
            Integer monthlyRent,
            Integer minDeposit,
            Integer maxDeposit,
            Integer minMonthlyRent,
            Integer maxMonthlyRent,
            Long regionId,
            List<RoomTypeInfo> roomTypes,
            List<RegionInfo> regions) {
        public Details {
            roomTypes = List.copyOf(roomTypes);
            regions = List.copyOf(regions);
        }
    }

    public record RoomTypeInfo(Long id, String name) {
    }

    public record RegionInfo(Long id, String fullName) {
    }
}
