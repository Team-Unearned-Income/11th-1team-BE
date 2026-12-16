package org.example.knockin.member.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.service.impl.MemberProfileQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberNameSearchQueryEventListener {
    private final MemberProfileQueryService service;

    @EventListener
    public void handle(MemberIdsByNameQueryEvent event) {
        event.complete(service.findMemberIdsByNameContaining(event.getName()));
    }
}
