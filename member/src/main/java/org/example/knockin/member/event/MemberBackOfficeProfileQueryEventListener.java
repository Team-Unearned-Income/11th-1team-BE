package org.example.knockin.member.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.service.impl.MemberProfileQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberBackOfficeProfileQueryEventListener {
    private final MemberProfileQueryService service;

    @EventListener
    public void handle(MemberBackOfficeProfileQueryEvent.ListRows event) {
        event.complete(service.findBackOfficeMemberRows(event.getPageable(), event.getRequest(), event.getMemberIds()));
    }

    @EventListener
    public void handle(MemberBackOfficeProfileQueryEvent.Detail event) {
        event.complete(service.findBackOfficeMemberDetail(event.getMemberId()));
    }
}
