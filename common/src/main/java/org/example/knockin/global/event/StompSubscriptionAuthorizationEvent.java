package org.example.knockin.global.event;

import java.security.Principal;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class StompSubscriptionAuthorizationEvent extends SynchronousQueryEvent<Boolean> {
    private final String destination;
    private final Principal principal;
}
