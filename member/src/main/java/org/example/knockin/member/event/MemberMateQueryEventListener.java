package org.example.knockin.member.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.service.impl.MemberMateQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberMateQueryEventListener {
    private final MemberMateQueryService service;

    @EventListener
    public void handle(MemberQueryEvent event) {
        event.complete(service.requireMemberId(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberLatestNameQueryEvent event) {
        event.complete(service.findLatestName(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberNamesQueryEvent event) {
        event.complete(service.findNames(event.getMemberIds()));
    }

    @EventListener
    public void handle(MatchingMembersQueryEvent event) {
        event.complete(service.findMatchingMembers(event.getExcludeMemberIds(), event.getLimit(), event.getLikedByMemberId(), event.getRequesterId()));
    }

    @EventListener
    public void handle(MatchingMemberQueryEvent event) {
        event.complete(service.findMatchingMember(event.getMemberId()));
    }
}
