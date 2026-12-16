package org.example.knockin.member.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.service.impl.MemberProfileQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberBoardQueryEventListener {
    private final MemberProfileQueryService service;

    @EventListener
    public void handle(BoardEligibleMembersQueryEvent event) {
        event.complete(service.findBoardEligibleMemberIds(event.getRequesterId(), event.getGender()));
    }

    @EventListener
    public void handle(MemberBoardProfilesQueryEvent event) {
        event.complete(service.findBoardProfiles(event.getMemberIds()));
    }
}
