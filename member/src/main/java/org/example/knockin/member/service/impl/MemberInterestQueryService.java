package org.example.knockin.member.service.impl;

import org.example.knockin.member.event.MemberInterestExistsQueryEvent;
import org.example.knockin.member.event.MemberInterestToggleEvent;
import org.example.knockin.member.event.MemberInterestsQueryEvent;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.service.impl.MemberInterestServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberInterestQueryService {
    private final MemberRepository memberRepository;
    private final MemberInterestServiceImpl memberInterestService;

    public List<Long> findActiveReceiverIds(Long senderId, List<Long> receiverIds) {
        return List.copyOf(memberInterestService.findActiveReceiverIdsBySenderIdAndReceiverIds(
                senderId, receiverIds));
    }

    public Boolean existsActiveInterest(Long senderId, Long receiverId) {
        return memberInterestService.existsActiveBySenderIdAndReceiverId(senderId, receiverId);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Boolean toggleInterest(Long senderId, Long receiverId) {
        Member sender = memberRepository.findById(senderId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        Member receiver = memberRepository.findById(receiverId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        memberInterestService.toggle(sender, receiver);
        return true;
    }
}
