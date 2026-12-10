package org.example.knockin.declaration.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.service.DeclarationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class BoardReportEventListener {
    private final DeclarationService declarationService;

    @EventListener
    public void handle(BoardReportRequestedEvent event) {
        declarationService.reportBoard(event.getBoardId(), event.getMemberId(), event.getReason());
        event.complete(true);
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(BoardReportsDeleteEvent event) {
        declarationService.deleteBoardReports(event.getBoardIds());
        event.complete(true);
    }
}
