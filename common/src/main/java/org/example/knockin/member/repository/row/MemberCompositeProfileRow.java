package org.example.knockin.member.repository.row;

import java.time.LocalDate;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.MemberPrivacyType;

public record MemberCompositeProfileRow(
        Gender gender,
        String name,
        String email,
        LocalDate birth,
        Long imageFileId,
        MemberPrivacyType privacyType) {
}
