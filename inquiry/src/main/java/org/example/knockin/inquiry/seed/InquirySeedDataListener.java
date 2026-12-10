package org.example.knockin.inquiry.seed;

import lombok.RequiredArgsConstructor;
import org.example.knockin.inquiry.service.impl.InquirySeedDataService;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class InquirySeedDataListener {
    private final InquirySeedDataService seedDataService;

    @EventListener
    public void handle(SeedDataEvents.CreateInquiries event) {
        event.complete(seedDataService.createInquiries(event.getMembers()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadInquiries event) {
        event.complete(seedDataService.createLoadInquiries(event.getMemberIds(), event.getAdminId(), event.getInquiryCategoryId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadInquiryCategories event) {
        event.complete(seedDataService.createLoadInquiryCategories(event.getRecordCount()));
    }
}
