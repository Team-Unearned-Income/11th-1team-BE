package org.example.knockin.member.event;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.service.impl.MemberInterestServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class MemberInterestEventListener {
    private final MemberRepository memberRepository;
    private final MemberInterestServiceImpl memberInterestService;

    @EventListener
    public void handle(MemberInterestsQueryEvent event) {
        event.complete(List.copyOf(memberInterestService.findActiveReceiverIdsBySenderIdAndReceiverIds(
                event.getSenderId(), event.getReceiverIds())));
    }

    @EventListener
    public void handle(MemberInterestExistsQueryEvent event) {
        event.complete(memberInterestService.existsActiveBySenderIdAndReceiverId(event.getSenderId(), event.getReceiverId()));
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(MemberInterestToggleEvent event) {
        Member sender = memberRepository.findById(event.getSenderId())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        Member receiver = memberRepository.findById(event.getReceiverId())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        memberInterestService.toggle(sender, receiver);
        event.complete(true);
    }
}
