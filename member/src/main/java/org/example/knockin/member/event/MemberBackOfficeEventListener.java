package org.example.knockin.member.event;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.AuthErrorCode;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.member.dto.BoMemberAuthDto;
import org.example.knockin.member.dto.BoMemberCancelDto;
import org.example.knockin.member.dto.BoMemberUnCancelDto;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.service.impl.MemberServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberBackOfficeEventListener {
    private final MemberServiceImpl memberService;

    @EventListener
    public void handle(MemberBackOfficeEvents.DeleteMember event) {
        Member member = requireMember(event.getId());
        memberService.setMemberState(member, MemberState.INACTIVE, event.getRequest().getRejectReason());
        event.complete(BoMemberCancelDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(MemberBackOfficeEvents.UnDeleteMember event) {
        Member member = requireMember(event.getId());
        memberService.setMemberState(member, MemberState.ACTIVE, "");
        event.complete(BoMemberUnCancelDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(MemberBackOfficeEvents.AuthMember event) {
        Member member = requireMember(event.getId());
        memberService.setMemberAuth(member, event.getRequest().getMemberRole());
        event.complete(BoMemberAuthDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(MemberBackOfficeEvents.RequireMember event) {
        event.complete(requireMember(event.getMemberId()).getId());
    }

    @EventListener
    public void handle(MemberBackOfficeEvents.SuspendReportedMember event) {
        memberService.findStateByMemberId(event.getMemberId()).rejectState(event.getReason());
        event.complete(true);
    }

    private Member requireMember(Long memberId) {
        return memberService.findById(memberId)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
    }
}
