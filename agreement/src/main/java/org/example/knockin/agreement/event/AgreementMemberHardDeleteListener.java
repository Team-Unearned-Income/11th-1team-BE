package org.example.knockin.agreement.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.service.AgreementService;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AgreementMemberHardDeleteListener {
    private final AgreementService agreementService;

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.Agreements event) {
        agreementService.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
