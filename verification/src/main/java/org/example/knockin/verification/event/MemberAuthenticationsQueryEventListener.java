package org.example.knockin.verification.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.service.impl.MemberAuthenticationsQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberAuthenticationsQueryEventListener {
    private final MemberAuthenticationsQueryService service;

    @EventListener
    public void handle(MemberAuthenticationsQueryEvent event) {
        event.complete(service.findAcceptedByMemberIds(event.getMemberIds()));
    }

    @EventListener
    public void handle(MemberAuthenticationTypesQueryEvent event) {
        event.complete(service.findAcceptedTypesByMemberId(event.getMemberId()));
    }
}
