package org.example.knockin.alarm.event;

public record InquiryReplyEvent(
        Long memberId,
        Long inquiryId
) {
}
