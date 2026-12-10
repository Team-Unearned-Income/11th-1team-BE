package org.example.knockin.declaration.service.impl;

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
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeclarationBackOfficeService {
    private final DeclarationService declarationService;
    private final ApplicationEventPublisher publisher;

    public BoReportWaitListDto.Response findReportWaitList(Pageable pageable) {
        return BoReportWaitListDto.Response.builder()
                .reportInfoList(declarationService.findReportWaitList(pageable)).build();
    }

    public BoReportDoneListDto.Response findReportDoneList(Pageable pageable) {
        return BoReportDoneListDto.Response.builder()
                .reportInfoList(declarationService.findReportDoneList(pageable)).build();
    }

    public BoReportHiddenDto.Response reportHidden(BoReportHiddenDto.Request request) {
        declarationService.reportHidden(request.getId(), request.getType(), request.getReason());
        return BoReportHiddenDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoReportNoActionDto.Response reportNoAction(BoReportNoActionDto.Request request) {
        declarationService.reportNoAction(request.getId(), request.getType());
        return BoReportNoActionDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public BoReportSuspendedDto.Response reportSuspended(BoReportSuspendedDto.Request request) {
        declarationService.reportSuspended(request.getId(), request.getType(), request.getReason());
        if (request.getType() == ReportType.MEMBER) {
            Long reportedMemberId = declarationService.findReportedMemberId(request.getId());
            new MemberBackOfficeEvents.SuspendReportedMember(reportedMemberId, request.getReason()).publish(publisher);
        }
        return BoReportSuspendedDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }
}
