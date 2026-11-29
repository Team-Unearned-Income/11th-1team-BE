package org.example.knockin.member.event;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.repository.BlockRepository;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.StateRepository;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberChatQueryEventListener {
    private final MemberRepository memberRepository;
    private final StateRepository stateRepository;
    private final BlockRepository blockRepository;
    private final BasicInformationServiceImpl basicInformationService;

    @EventListener
    public void handle(MemberExistsQueryEvent event) {
        event.complete(memberRepository.findById(event.getMemberId())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND)).getId());
    }

    @EventListener
    public void handle(MemberActiveValidationEvent event) {
        if (stateRepository.findByMemberId(event.getMemberId()).getFirst().getStates() != MemberState.ACTIVE) {
            throw new BusinessException(MemberErrorCode.NOT_ACTIVE_MEMBER);
        }
        event.complete(true);
    }

    @EventListener
    public void handle(MemberBlockQueryEvent event) {
        event.complete(blockRepository.existsActiveBlockBetweenMembers(event.getFirstMemberId(), event.getSecondMemberId()));
    }

    @EventListener
    public void handle(MemberChatProfileQueryEvent event) {
        event.complete(basicInformationService.findChattingRoomBasicInfoRowByMemberId(event.getMemberId()));
    }

    @EventListener
    public void handle(MemberChatProfilesQueryEvent event) {
        event.complete(List.copyOf(basicInformationService.findChattingRoomBasicInfoRows(event.getMemberIds())));
    }

    @EventListener
    public void handle(ExistingMemberIdsQueryEvent event) {
        event.complete(memberRepository.findAllById(event.getMemberIds()).stream().map(member -> member.getId()).toList());
    }
}
