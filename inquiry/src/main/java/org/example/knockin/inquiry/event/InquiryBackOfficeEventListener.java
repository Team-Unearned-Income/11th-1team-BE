package org.example.knockin.inquiry.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.inquiry.service.impl.InquiryBackOfficeService;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InquiryBackOfficeEventListener {
    private final InquiryBackOfficeService service;

    @EventListener
    public void handle(InquiryBackOfficeEvents.SaveInquiryReply event) {
        event.complete(service.saveInquiryReply(event.getRequest(), event.getMemberId()));
    }

    @EventListener
    public void handle(InquiryBackOfficeEvents.FindInquirieList event) {
        event.complete(service.findInquirieList(event.getPageable(), event.getRequest()));
    }

    @EventListener
    public void handle(InquiryBackOfficeEvents.FindInquirie event) {
        event.complete(service.findInquirie(event.getId()));
    }
}
