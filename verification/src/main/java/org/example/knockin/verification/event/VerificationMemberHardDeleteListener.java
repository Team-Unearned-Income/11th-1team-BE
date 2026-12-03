package org.example.knockin.verification.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.service.AuthenticationService;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VerificationMemberHardDeleteListener {
    private final AuthenticationService authenticationService;

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.Authentications event) {
        authenticationService.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
