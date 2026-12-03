package org.example.knockin.member.event;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberMateQueryEventListener {
    private final MemberRepository memberRepository;
    private final BasicInformationServiceImpl basicInformationService;

    @EventListener
    public void handle(MemberQueryEvent event) {
        event.complete(memberRepository.findById(event.getMemberId())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND)));
    }

    @EventListener
    public void handle(MemberLatestNameQueryEvent event) {
        event.complete(basicInformationService.findLatestBasicInformation(event.getMemberId()).getName());
    }

    @EventListener
    public void handle(MemberNamesQueryEvent event) {
        event.complete(List.copyOf(memberRepository.findAllWithNameRowById(event.getMemberIds())));
    }

    @EventListener
    public void handle(MatchingMembersQueryEvent event) {
        event.complete(List.copyOf(memberRepository.findMatchingBasicRow(event.getExcludeMemberIds(),
                event.getLimit(), event.getLikedByMemberId(), event.getRequesterId())));
    }

    @EventListener
    public void handle(MatchingMemberQueryEvent event) {
        event.complete(memberRepository.findMatchingBasicRowById(event.getMemberId()));
    }
}
