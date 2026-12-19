package org.example.knockin.payment.seed;

import lombok.RequiredArgsConstructor;
import org.example.knockin.payment.service.impl.PaymentSeedDataService;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class PaymentSeedDataListener {
    private final PaymentSeedDataService seedDataService;

    @EventListener
    public void handle(SeedDataEvents.CreatePayments event) {
        event.complete(seedDataService.createPayments(event.getMemberId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadPayments event) {
        event.complete(seedDataService.createLoadPayments(event.getMemberIds()));
    }
}
