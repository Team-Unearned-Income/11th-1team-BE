package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.AccountNotificationService;
import org.example.knockin.member.service.MemberStateActiveEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class MemberEventListener {
    private final AccountNotificationService service;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(MemberStateActiveEvent event) {
        service.notifyMemberActivated(event.memberId());
    }
}
