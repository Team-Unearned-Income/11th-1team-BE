package org.example.knockin.room.repository;

import java.util.List;
import org.example.knockin.room.repository.row.MatchingOfferProfileRow;
import org.example.knockin.room.repository.row.OfferProfileSourceRow;

public interface RoomOfferProfileRepositoryCustom {
    List<OfferProfileSourceRow> findOfferSourcesByMemberIds(List<Long> memberIds);
}
