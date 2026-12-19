package org.example.knockin.util.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.util.service.impl.BackOfficeMemberQueryService;
import org.example.knockin.declaration.event.DeclarationBackOfficeEvents;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.example.knockin.verification.event.VerificationBackOfficeEvents;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BackOfficeMemberQueryEventListener {
    private final BackOfficeMemberQueryService service;

    @EventListener
    public void handle(MemberBackOfficeEvents.FindMemberList event) {
        event.complete(service.findMembers(event.getPageable(), event.getRequest()));
    }

    @EventListener
    public void handle(MemberBackOfficeEvents.FindMember event) {
        event.complete(service.findMember(event.getId()));
    }
}
