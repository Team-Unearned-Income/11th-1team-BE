package org.example.knockin.board.repository.row;

import java.util.List;

public record BoardSearchScope(
        List<Long> roomTypeIds,
        List<Long> regionIds,
        List<Long> keywordRoomTypeIds,
        List<Long> keywordRegionIds,
        List<Long> eligibleMemberIds
) {
}
