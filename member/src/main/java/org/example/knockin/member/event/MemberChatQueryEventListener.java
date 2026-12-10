package org.example.knockin.member.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.service.impl.MemberChatQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberChatQueryEventListener {
    private final MemberChatQueryService service;

    @EventListener
    public void handle(MemberExistsQueryEvent event) {
        event.complete(service.requireMemberId(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberActiveValidationEvent event) {
        event.complete(service.requireActive(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberBlockQueryEvent event) {
        event.complete(service.isBlocked(event.getFirstMemberId(), event.getSecondMemberId()));
    }

    @EventListener
    public void handle(MemberChatProfileQueryEvent event) {
        event.complete(service.findChatProfile(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberChatProfilesQueryEvent event) {
        event.complete(service.findChatProfiles(event.getMemberIds()));
    }

    @EventListener
    public void handle(ExistingMemberIdsQueryEvent event) {
        event.complete(service.findExistingIds(event.getMemberIds()));
    }
}
