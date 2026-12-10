package org.example.knockin.room.repository;

import java.util.List;
import org.example.knockin.room.repository.row.MatchingOfferProfileRow;

public interface RoomOfferProfileRepositoryCustom {
    List<org.example.knockin.room.repository.row.OfferProfileSourceRow> findOfferSourcesByMemberIds(List<Long> memberIds);
}
