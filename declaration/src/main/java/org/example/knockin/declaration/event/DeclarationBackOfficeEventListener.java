package org.example.knockin.declaration.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.service.impl.DeclarationBackOfficeService;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeclarationBackOfficeEventListener {
    private final DeclarationBackOfficeService service;

    @EventListener
    public void handle(DeclarationBackOfficeEvents.FindReportWaitList event) {
        event.complete(service.findReportWaitList(event.getPageable()));
    }

    @EventListener
    public void handle(DeclarationBackOfficeEvents.FindReportDoneList event) {
        event.complete(service.findReportDoneList(event.getPageable()));
    }

    @EventListener
    public void handle(DeclarationBackOfficeEvents.ReportHidden event) {
        event.complete(service.reportHidden(event.getRequest()));
    }

    @EventListener
    public void handle(DeclarationBackOfficeEvents.ReportNoAction event) {
        event.complete(service.reportNoAction(event.getRequest()));
    }

    @EventListener
    public void handle(DeclarationBackOfficeEvents.ReportSuspended event) {
        event.complete(service.reportSuspended(event.getRequest()));
    }
}
