package org.example.knockin.inquiry.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.inquiry.service.InquiryService;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InquiryMemberHardDeleteListener {
    private final InquiryService inquiryService;

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.Inquiries event) {
        inquiryService.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
