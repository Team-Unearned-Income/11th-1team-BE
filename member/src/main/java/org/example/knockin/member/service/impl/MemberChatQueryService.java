package org.example.knockin.member.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.event.ExistingMemberIdsQueryEvent;
import org.example.knockin.member.event.MemberActiveValidationEvent;
import org.example.knockin.member.event.MemberBlockQueryEvent;
import org.example.knockin.member.event.MemberChatProfileQueryEvent;
import org.example.knockin.member.event.MemberChatProfilesQueryEvent;
import org.example.knockin.member.event.MemberCompositeQueryEvent;
import org.example.knockin.member.event.MemberExistsQueryEvent;
import org.example.knockin.member.repository.BlockRepository;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.StateRepository;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberChatQueryService {
    private final MemberRepository memberRepository;
    private final StateRepository stateRepository;
    private final BlockRepository blockRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Long requireMemberId(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND)).getId();
    }

    public Boolean requireActive(Long memberId) {
        if (stateRepository.findByMemberId(memberId).getFirst().getStates() != MemberState.ACTIVE) {
            throw new BusinessException(MemberErrorCode.NOT_ACTIVE_MEMBER);
        }
        return true;
    }

    public Boolean isBlocked(Long firstMemberId, Long secondMemberId) {
        return blockRepository.existsActiveBlockBetweenMembers(firstMemberId, secondMemberId);
    }

    public ChattingRoomBasicInfoRow findChatProfile(Long memberId) {
        return new MemberCompositeQueryEvent.ChatProfile(memberId).publish(eventPublisher)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.BASIC_INFO_NOT_FOUND));
    }

    public List<ChattingRoomBasicInfoRow> findChatProfiles(List<Long> memberIds) {
        return new MemberCompositeQueryEvent.ChatProfiles(memberIds).publish(eventPublisher);
    }

    public List<Long> findExistingIds(List<Long> memberIds) {
        return memberRepository.findAllById(memberIds).stream().map(member -> member.getId()).toList();
    }
}
