package org.example.knockin.verification.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.service.impl.VerificationBackOfficeService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VerificationBackOfficeEventListener {
    private final VerificationBackOfficeService service;

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindVerificationApproves event) {
        event.complete(service.findVerificationApproves(event.getPageable()));
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindVerificationCancels event) {
        event.complete(service.findVerificationCancels(event.getPageable()));
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindVerificationsList event) {
        event.complete(service.findVerificationsList(event.getPageable()));
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindVerifications event) {
        event.complete(service.findVerifications(event.getId()));
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.SaveVerifications event) {
        event.complete(service.saveVerifications(event.getId()));
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.DeleteVerifications event) {
        event.complete(service.deleteVerifications(event.getId(), event.getRejectReason()));
    }
}
