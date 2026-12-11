package org.example.knockin.declaration.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.service.DeclarationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberReportCountQueryEventListener {
    private final DeclarationService declarationService;

    @EventListener
    public void handle(DeclarationBackOfficeEvents.CountMemberReports event) {
        event.complete(declarationService.countMemberReports(event.getMemberId()));
    }
}
