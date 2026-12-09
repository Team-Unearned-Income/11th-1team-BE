package org.example.knockin.member.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.member.service.impl.MemberServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberHardDeleteChunkEventListener {
    private final MemberServiceImpl memberService;

    @EventListener
    public void handle(MemberHardDeleteChunkEvent event) {
        memberService.hardDeleteMember(event.getMemberIds(), event.getCutoff());
        event.complete(true);
    }
}
