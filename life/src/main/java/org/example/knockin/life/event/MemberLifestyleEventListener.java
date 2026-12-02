package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.MemberLifePatternService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class MemberLifestyleEventListener {
    private final MemberLifePatternService memberLifePatternService;

    @EventListener
    public void handle(MemberLifestyleEvent.Save event) {
        event.complete(!memberLifePatternService.saveMemberLifePatterns(event.getMemberId(), event.getLifestyleIds()).isEmpty());
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(MemberLifestyleEvent.Modify event) {
        memberLifePatternService.modifyLifeStyle(event.getRequest(), event.getMemberId());
        memberLifePatternService.modifyLifeStyleLog(event.getMemberId());
        event.complete(true);
    }

    @EventListener
    public void handle(MemberLifestyleEvent.Exists event) {
        event.complete(memberLifePatternService.isExistsLifeStyle(event.getMemberId()));
    }
}
