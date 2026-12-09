package org.example.knockin.member.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.service.impl.MemberServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberAuthenticationEventListener {

    private final MemberServiceImpl memberService;

    @EventListener
    public void handle(MemberAuthenticationEvents.FindMember event) {
        event.complete(memberService.findById(event.getMemberId()).map(MemberAuthenticationEventListener::toPrincipal));
    }

    @EventListener
    public void handle(MemberAuthenticationEvents.GetOrRegisterMember event) {
        event.complete(toPrincipal(memberService.getOrSave(event.getUserInfo())));
    }

    @EventListener
    public void handle(MemberAuthenticationEvents.FindLoginResponse event) {
        event.complete(memberService.findMemberForLogin(event.getMemberId()));
    }

    private static MemberPrincipalDto toPrincipal(Member member) {
        return new MemberPrincipalDto(member.getId(), member.getProviderId(), member.getProviderType(), member.getRole());
    }
}
