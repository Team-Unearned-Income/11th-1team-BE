package org.example.knockin.board.repository.row;

import java.time.LocalDateTime;

public record BackOfficeBoardListRow(
        Long boardId,
        String title,
        String writer,
        LocalDateTime comeableDate,
        Boolean deleted,
        LocalDateTime createdAt,
        Boolean comeableDateNegotiable,
        Long regionId
) {
}
