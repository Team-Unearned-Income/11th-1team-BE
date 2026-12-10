package org.example.knockin.verification.service.impl;

import org.example.knockin.verification.event.VerificationBackOfficeEvents;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.repository.BackOfficeMemberQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BackOfficeMemberVerificationQueryService {
    private final BackOfficeMemberQueryRepository repository;

    public java.util.List<org.example.knockin.member.dto.BoMemberListDto.Response.MemberInfo> findMemberRows(org.springframework.data.domain.Pageable pageable, org.example.knockin.member.dto.BoMemberListDto.Request request) {
        return repository.findBackOfficeMemberList(pageable, request);
    }

    public Optional<org.example.knockin.member.dto.BoMemberDetailDto.Response> findMemberDetail(Long memberId) {
        return Optional.ofNullable(repository.findBackOfficeMember(memberId));
    }
}
