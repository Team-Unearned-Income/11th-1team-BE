package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.RoommateDeleteNotificationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
@RequiredArgsConstructor
public class RoommateDeleteAlarmEventListener {
    private final RoommateDeleteNotificationService service;

    @EventListener
    public void accept(RoommateDeleteAlarmEvent event) {
        if (!TransactionSynchronizationManager.isActualTransactionActive() || !TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("룸메이트 끊기 알림은 트랜잭션 안에서 발행해야 합니다.");
        }

        event.complete(Boolean.TRUE);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notifyAfterCommit(RoommateDeleteAlarmEvent event) {
        service.roommateDeleteNotification(event.getReceiverId(), event.getSenderName());
    }
}
