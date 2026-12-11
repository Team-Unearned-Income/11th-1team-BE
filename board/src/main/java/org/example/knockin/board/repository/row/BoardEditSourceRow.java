package org.example.knockin.board.repository.row;

import java.time.LocalDateTime;

public record BoardEditSourceRow(
        String title,
        Integer deposit,
        Integer monthlyRent,
        Integer managementCost,
        Long roomTypeId,
        Long regionId,
        Boolean comeableDateNegotiable,
        LocalDateTime comeableDate,
        String contents
) {
}
