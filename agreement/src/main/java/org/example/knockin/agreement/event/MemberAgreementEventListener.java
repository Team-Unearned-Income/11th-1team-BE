package org.example.knockin.agreement.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.service.AgreementService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberAgreementEventListener {
    private final AgreementService agreementService;

    @EventListener
    public void handle(MemberAgreementEvent.Save event) {
        event.complete(!agreementService.saveMemberAgreement(event.getAgreementIds(), event.getMemberId()));
    }

    @EventListener
    public void handle(MemberAgreementEvent.Modify event) {
        agreementService.modifyMemberAgreement(event.getAgreementIds(), event.getMemberId());
        event.complete(true);
    }
}
