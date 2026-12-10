package org.example.knockin.board.repository.row;

import java.time.LocalDateTime;

public record BackOfficeBoardDetailRow(
        Long thumbnailFileId,
        String title,
        String writer,
        Long writerId,
        Long regionId,
        Long deposit,
        Long monthlyRent,
        Boolean comeableDateNegotiable,
        LocalDateTime comeableDate,
        LocalDateTime createdAt,
        Long hits,
        Boolean deleted
) {
}
