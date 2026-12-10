package org.example.knockin.member.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.event.MatchingMemberQueryEvent;
import org.example.knockin.member.event.MatchingMembersQueryEvent;
import org.example.knockin.member.event.MemberLatestNameQueryEvent;
import org.example.knockin.member.event.MemberNamesQueryEvent;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.row.MatchingBasicInfoRow;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberMateQueryService {
    private final MemberRepository memberRepository;
    private final BasicInformationServiceImpl basicInformationService;

    public Member requireMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
    }

    public String findLatestName(Long memberId) {
        return basicInformationService.findLatestBasicInformation(memberId).getName();
    }

    public List<MemberWithNameRow> findNames(List<Long> memberIds) {
        return List.copyOf(memberRepository.findAllWithNameRowById(memberIds));
    }

    public List<MatchingBasicInfoRow> findMatchingMembers(List<Long> excludeMemberIds, int limit, Long likedByMemberId, Long requesterId) {
        return List.copyOf(memberRepository.findMatchingBasicRow(excludeMemberIds,
                limit, likedByMemberId, requesterId));
    }

    public Optional<MatchingBasicInfoRow> findMatchingMember(Long memberId) {
        return memberRepository.findMatchingBasicRowById(memberId);
    }
}
