package org.example.knockin.util.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.event.DeclarationBackOfficeEvents;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.example.knockin.verification.event.VerificationBackOfficeEvents;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BackOfficeMemberQueryService {
    private final ApplicationEventPublisher publisher;

    public BoMemberListDto.Response findMembers(Pageable pageable, BoMemberListDto.Request request) {
        List<BoMemberListDto.Response.MemberInfo> members = new VerificationBackOfficeEvents.FindMemberRows(pageable, request)
                .publish(publisher);
        return BoMemberListDto.Response.builder()
                .memberInfoList(members)
                .build();
    }

    public Optional<BoMemberDetailDto.Response> findMember(Long id) {
        new MemberBackOfficeEvents.RequireMember(id).publish(publisher);
        Optional<BoMemberDetailDto.Response> member = new VerificationBackOfficeEvents.FindMemberDetail(id).publish(publisher);
        member.ifPresent(detail -> detail.setReportCount(new DeclarationBackOfficeEvents.CountMemberReports(id)
                .publish(publisher)));
        return member;
    }
}
