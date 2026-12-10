package org.example.knockin.verification.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.entity.AuthenticationType;
import org.example.knockin.verification.event.MemberAuthenticationTypesQueryEvent;
import org.example.knockin.verification.event.MemberAuthenticationsQueryEvent;
import org.example.knockin.verification.repository.AuthenticationRepository;
import org.example.knockin.verification.repository.row.MemberAuthenticationRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberAuthenticationsQueryService {
    private final AuthenticationRepository authenticationRepository;

    public List<MemberAuthenticationRow> findAcceptedByMemberIds(List<Long> memberIds) {
        return authenticationRepository.findAcceptedByMemberIds(memberIds);
    }

    public List<AuthenticationType> findAcceptedTypesByMemberId(Long memberId) {
        return authenticationRepository.getAcceptedAuthenticationTypeByMemberId(memberId);
    }
}
