package org.example.knockin.board.repository.row;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.example.knockin.member.entity.Gender;

public record BoardDetailSourceRow(
        Long boardId,
        String title,
        Integer deposit,
        Integer managementCost,
        Integer monthlyRent,
        Long roomTypeId,
        Long regionId,
        Boolean comeableDateNegotiable,
        LocalDateTime comeableDate,
        LocalDateTime createdAt,
        Long hits,
        String contents,
        Long memberId,
        String memberName,
        Long profileFileId,
        LocalDate birth,
        Gender gender
) {
}
