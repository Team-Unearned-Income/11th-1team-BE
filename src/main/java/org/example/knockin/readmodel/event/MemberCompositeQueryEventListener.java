package org.example.knockin.readmodel.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.event.MemberCompositeQueryEvent;
import org.example.knockin.readmodel.service.MemberCompositeQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberCompositeQueryEventListener {
    private final MemberCompositeQueryService service;

    @EventListener
    public void handle(MemberCompositeQueryEvent.Login event) {
        event.complete(service.findLogin(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberCompositeQueryEvent.Profile event) {
        event.complete(service.findProfile(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberCompositeQueryEvent.ProfileInfo event) {
        event.complete(service.findProfileInfo(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberCompositeQueryEvent.Preferences event) {
        event.complete(service.findPreferences(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberCompositeQueryEvent.MatchingCandidates event) {
        event.complete(service.findMatchingCandidates(event.getExcludeMemberIds(), event.getLimit(),
                event.getLikedByMemberId(), event.getRequesterId()));
    }

    @EventListener
    public void handle(MemberCompositeQueryEvent.MatchingCandidate event) {
        event.complete(service.findMatchingCandidate(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberCompositeQueryEvent.ChatProfile event) {
        event.complete(service.findChatProfile(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberCompositeQueryEvent.ChatProfiles event) {
        event.complete(service.findChatProfiles(event.getMemberIds()));
    }
}
