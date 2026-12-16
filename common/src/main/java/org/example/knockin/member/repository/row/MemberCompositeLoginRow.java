package org.example.knockin.member.repository.row;

public record MemberCompositeLoginRow(
        Long memberId,
        String name,
        boolean deleted,
        boolean active,
        String rejectReason,
        boolean basicInformationExists) {
}
