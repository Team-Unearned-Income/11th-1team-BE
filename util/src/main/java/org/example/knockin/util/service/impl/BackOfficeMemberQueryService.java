package org.example.knockin.util.service.impl;


import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.event.DeclarationBackOfficeEvents;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.example.knockin.verification.event.VerificationBackOfficeEvents;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BackOfficeMemberQueryService {
    private final ApplicationEventPublisher publisher;

    public BoMemberListDto.Response findMembers(org.springframework.data.domain.Pageable pageable, BoMemberListDto.Request request) {
        var members = new VerificationBackOfficeEvents.FindMemberRows(pageable, request)
                .publish(publisher);
        return BoMemberListDto.Response.builder()
                .memberInfoList(members)
                .build();
    }

    public java.util.Optional<org.example.knockin.member.dto.BoMemberDetailDto.Response> findMember(Long id) {
        new MemberBackOfficeEvents.RequireMember(id).publish(publisher);
        var member = new VerificationBackOfficeEvents.FindMemberDetail(id).publish(publisher);
        member.ifPresent(detail -> detail.setReportCount(new DeclarationBackOfficeEvents.CountMemberReports(id)
                .publish(publisher)));
        return member;
    }
}
