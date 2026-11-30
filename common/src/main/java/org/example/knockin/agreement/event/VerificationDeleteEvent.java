package org.example.knockin.agreement.event;

public record VerificationDeleteEvent(
        Long memberId,
        String rejectReason
) {
}
