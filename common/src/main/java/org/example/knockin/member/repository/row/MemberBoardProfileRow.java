package org.example.knockin.member.repository.row;

import java.time.LocalDate;
import org.example.knockin.member.entity.Gender;

public record MemberBoardProfileRow(Long memberId, String name, Long fileId, LocalDate birth, Gender gender) {
}
