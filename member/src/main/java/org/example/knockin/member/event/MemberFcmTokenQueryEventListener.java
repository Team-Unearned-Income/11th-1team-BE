package org.example.knockin.member.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.service.impl.MemberFcmTokenQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberFcmTokenQueryEventListener {
    private final MemberFcmTokenQueryService service;

    @EventListener
    public void handle(MemberFcmTokenQueryEvent event) {
        event.complete(service.findToken(event.getMemberId()));
    }
}
