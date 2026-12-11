package org.example.knockin.board.repository.row;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.example.knockin.member.entity.Gender;

public record BoardListSourceRow(
        Long boardId,
        String title,
        Integer deposit,
        Integer monthlyRent,
        Integer managementCost,
        LocalDateTime comeableDate,
        Long hits,
        Long roomTypeId,
        Long regionId,
        Long memberId,
        String memberName,
        Long profileFileId,
        LocalDate memberBirth,
        Gender memberGender,
        LocalDateTime createdAt
) {
}
