package org.example.knockin.verification.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.service.impl.AuthenticationServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberVerificationListQueryEventListener {
    private final AuthenticationServiceImpl authenticationService;

    @EventListener
    public void handle(MemberVerificationListQueryEvent event) {
        event.complete(authenticationService.findVerificationList(event.getPageable(), event.getMemberId()));
    }
}
