package org.example.knockin.verification.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.verification.event.VerificationBackOfficeEvents;
import org.example.knockin.verification.repository.BackOfficeMemberQueryRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BackOfficeMemberVerificationQueryService {
    private final BackOfficeMemberQueryRepository repository;

    public List<BoMemberListDto.Response.MemberInfo> findMemberRows(Pageable pageable, BoMemberListDto.Request request) {
        return repository.findBackOfficeMemberList(pageable, request);
    }

    public Optional<BoMemberDetailDto.Response> findMemberDetail(Long memberId) {
        return Optional.ofNullable(repository.findBackOfficeMember(memberId));
    }
}
