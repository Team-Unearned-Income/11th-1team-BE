package org.example.knockin.chat.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.service.impl.ChatSubscriptionService;
import org.example.knockin.global.event.StompSubscriptionAuthorizationEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatStompSubscriptionEventListener {
    private final ChatSubscriptionService service;

    @EventListener
    public void authorize(StompSubscriptionAuthorizationEvent event) {
        event.complete(service.authorize(event.getDestination(), event.getPrincipal()));
    }
}
