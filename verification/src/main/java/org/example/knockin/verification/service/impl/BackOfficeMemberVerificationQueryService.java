package org.example.knockin.verification.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.event.MemberBackOfficeProfileQueryEvent;
import org.example.knockin.verification.repository.AuthenticationRepository;
import org.example.knockin.verification.entity.Authentication;
import org.example.knockin.verification.entity.AuthenticationType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BackOfficeMemberVerificationQueryService {
    private final AuthenticationRepository authenticationRepository;
    private final ApplicationEventPublisher eventPublisher;

    public List<BoMemberListDto.Response.MemberInfo> findMemberRows(Pageable pageable, BoMemberListDto.Request request) {
        List<Long> memberIds = request.getSearchApproveType() == null ? null
                : authenticationRepository.findMemberIdsByApprovalStatus(request.getSearchApproveType());
        if (memberIds != null && memberIds.isEmpty()) return List.of();
        List<BoMemberListDto.Response.MemberInfo> rows = new MemberBackOfficeProfileQueryEvent.ListRows(pageable, request, memberIds)
                .publish(eventPublisher);
        if (rows.isEmpty()) return rows;
        Map<Long, AuthenticationType> types = authenticationRepository.findByMemberIdIn(rows.stream()
                        .map(BoMemberListDto.Response.MemberInfo::getId).toList()).stream()
                .collect(Collectors.toMap(Authentication::getMemberId, Authentication::getType,
                        (first, ignored) -> first));
        rows.forEach(row -> row.setAuthenticationType(types.get(row.getId())));
        return rows;
    }

    public Optional<BoMemberDetailDto.Response> findMemberDetail(Long memberId) {
        Optional<BoMemberDetailDto.Response> result = new MemberBackOfficeProfileQueryEvent.Detail(memberId)
                .publish(eventPublisher);
        result.ifPresent(detail -> detail.setAuthenticationInfoList(authenticationRepository.findByMemberId(memberId)
                .stream().map(authentication -> BoMemberDetailDto.Response.AuthenticationInfo.builder()
                        .authenticationType(authentication.getType())
                        .authenticationEmail(authentication.getEmail()).build()).toList()));
        return result;
    }
}
