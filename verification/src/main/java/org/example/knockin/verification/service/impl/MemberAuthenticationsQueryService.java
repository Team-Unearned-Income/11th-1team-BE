package org.example.knockin.verification.service.impl;

import org.example.knockin.verification.event.MemberAuthenticationTypesQueryEvent;
import org.example.knockin.verification.event.MemberAuthenticationsQueryEvent;
import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.repository.AuthenticationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberAuthenticationsQueryService {
    private final AuthenticationRepository authenticationRepository;

    public java.util.List<org.example.knockin.verification.repository.row.MemberAuthenticationRow> findAcceptedByMemberIds(java.util.List<Long> memberIds) {
        return authenticationRepository.findAcceptedByMemberIds(memberIds);
    }

    public java.util.List<org.example.knockin.verification.entity.AuthenticationType> findAcceptedTypesByMemberId(Long memberId) {
        return authenticationRepository.getAcceptedAuthenticationTypeByMemberId(memberId);
    }
}
