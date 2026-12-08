package org.example.knockin.util.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.event.DeclarationBackOfficeEvents;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.example.knockin.verification.event.VerificationBackOfficeEvents;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BackOfficeMemberQueryEventListener {
    private final ApplicationEventPublisher publisher;

    @EventListener
    public void handle(MemberBackOfficeEvents.FindMemberList event) {
        var members = new VerificationBackOfficeEvents.FindMemberRows(event.getPageable(), event.getRequest())
                .publish(publisher);
        event.complete(BoMemberListDto.Response.builder()
                .memberInfoList(members)
                .build());
    }

    @EventListener
    public void handle(MemberBackOfficeEvents.FindMember event) {
        Long id = event.getId();
        new MemberBackOfficeEvents.RequireMember(id).publish(publisher);
        var member = new VerificationBackOfficeEvents.FindMemberDetail(id).publish(publisher);
        member.ifPresent(detail -> detail.setReportCount(new DeclarationBackOfficeEvents.CountMemberReports(id)
                .publish(publisher)));
        event.complete(member);
    }
}
