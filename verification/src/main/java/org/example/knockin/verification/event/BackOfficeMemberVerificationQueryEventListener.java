package org.example.knockin.verification.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.service.impl.BackOfficeMemberVerificationQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BackOfficeMemberVerificationQueryEventListener {
    private final BackOfficeMemberVerificationQueryService service;

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindMemberRows event) {
        event.complete(service.findMemberRows(event.getPageable(), event.getRequest()));
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindMemberDetail event) {
        event.complete(service.findMemberDetail(event.getMemberId()));
    }
}
