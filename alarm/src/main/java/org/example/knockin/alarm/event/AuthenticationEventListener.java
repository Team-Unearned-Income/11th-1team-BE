package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.event.VerificationDeleteEvent;
import org.example.knockin.agreement.event.VerificationSaveEvent;
import org.example.knockin.alarm.service.impl.AccountNotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class AuthenticationEventListener {
    private final AccountNotificationService service;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(VerificationSaveEvent event) {
        service.notifyVerificationApproved(event.memberId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(VerificationDeleteEvent event) {
        service.notifyVerificationRejected(event.memberId(), event.rejectReason());
    }
}
