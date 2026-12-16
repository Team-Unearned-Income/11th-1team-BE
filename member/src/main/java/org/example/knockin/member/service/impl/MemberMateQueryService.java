package org.example.knockin.member.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.row.MatchingBasicInfoRow;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.example.knockin.member.event.MemberCompositeQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberMateQueryService {
    private final MemberRepository memberRepository;
    private final BasicInformationServiceImpl basicInformationService;
    private final ApplicationEventPublisher eventPublisher;

    public Long requireMemberId(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND)).getId();
    }

    public String findLatestName(Long memberId) {
        return basicInformationService.findLatestBasicInformation(memberId).getName();
    }

    public List<MemberWithNameRow> findNames(List<Long> memberIds) {
        return List.copyOf(memberRepository.findAllWithNameRowById(memberIds));
    }

    public List<MatchingBasicInfoRow> findMatchingMembers(List<Long> excludeMemberIds, int limit, Long likedByMemberId, Long requesterId) {
        return new MemberCompositeQueryEvent.MatchingCandidates(excludeMemberIds, limit,
                likedByMemberId, requesterId).publish(eventPublisher);
    }

    public Optional<MatchingBasicInfoRow> findMatchingMember(Long memberId) {
        return new MemberCompositeQueryEvent.MatchingCandidate(memberId).publish(eventPublisher);
    }
}
