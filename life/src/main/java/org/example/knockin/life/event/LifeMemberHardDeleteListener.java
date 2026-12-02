package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.MemberLifePatternService;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LifeMemberHardDeleteListener {
    private final MemberLifePatternService memberLifePatternService;

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.LifePatterns event) {
        memberLifePatternService.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
