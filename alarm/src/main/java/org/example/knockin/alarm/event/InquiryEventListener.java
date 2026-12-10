package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.AccountNotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class InquiryEventListener {
    private final AccountNotificationService service;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notifyAlarm(InquiryReplyEvent event) {
        service.notifyInquiryReply(event.memberId());
    }
}
