package org.example.knockin.member.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.service.impl.MemberInterestQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberInterestEventListener {
    private final MemberInterestQueryService service;

    @EventListener
    public void handle(MemberInterestsQueryEvent event) {
        event.complete(service.findActiveReceiverIds(event.getSenderId(), event.getReceiverIds()));
    }

    @EventListener
    public void handle(MemberInterestExistsQueryEvent event) {
        event.complete(service.existsActiveInterest(event.getSenderId(), event.getReceiverId()));
    }

    @EventListener
    public void handle(MemberInterestToggleEvent event) {
        event.complete(service.toggleInterest(event.getSenderId(), event.getReceiverId()));
    }
}
