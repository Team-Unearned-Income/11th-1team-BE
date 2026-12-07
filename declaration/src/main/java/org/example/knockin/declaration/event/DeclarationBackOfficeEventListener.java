package org.example.knockin.declaration.event;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.dto.BoReportDoneListDto;
import org.example.knockin.declaration.dto.BoReportHiddenDto;
import org.example.knockin.declaration.dto.BoReportNoActionDto;
import org.example.knockin.declaration.dto.BoReportSuspendedDto;
import org.example.knockin.declaration.dto.BoReportWaitListDto;
import org.example.knockin.declaration.service.DeclarationService;
import org.example.knockin.global.util.ReportType;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeclarationBackOfficeEventListener {
    private final DeclarationService declarationService;
    private final ApplicationEventPublisher publisher;

    @EventListener
    public void handle(DeclarationBackOfficeEvents.FindReportWaitList event) {
        event.complete(BoReportWaitListDto.Response.builder()
                .reportInfoList(declarationService.findReportWaitList(event.getPageable())).build());
    }

    @EventListener
    public void handle(DeclarationBackOfficeEvents.FindReportDoneList event) {
        event.complete(BoReportDoneListDto.Response.builder()
                .reportInfoList(declarationService.findReportDoneList(event.getPageable())).build());
    }

    @EventListener
    public void handle(DeclarationBackOfficeEvents.ReportHidden event) {
        BoReportHiddenDto.Request request = event.getRequest();
        declarationService.reportHidden(request.getId(), request.getType(), request.getReason());
        event.complete(BoReportHiddenDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(DeclarationBackOfficeEvents.ReportNoAction event) {
        BoReportNoActionDto.Request request = event.getRequest();
        declarationService.reportNoAction(request.getId(), request.getType());
        event.complete(BoReportNoActionDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(DeclarationBackOfficeEvents.ReportSuspended event) {
        BoReportSuspendedDto.Request request = event.getRequest();
        declarationService.reportSuspended(request.getId(), request.getType(), request.getReason());
        if (request.getType() == ReportType.MEMBER) {
            Long reportedMemberId = declarationService.findReportedMemberId(request.getId());
            new MemberBackOfficeEvents.SuspendReportedMember(reportedMemberId, request.getReason()).publish(publisher);
        }
        event.complete(BoReportSuspendedDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }
}
