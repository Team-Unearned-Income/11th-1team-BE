package org.example.knockin.member.repository.row;

import java.time.LocalDate;
import org.example.knockin.member.entity.Gender;

public record MemberCompositeCandidateRow(
        Long memberId,
        Long imageFileId,
        String name,
        LocalDate birth,
        Gender gender) {
}
