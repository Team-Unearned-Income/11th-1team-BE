package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.LifestyleUpdateService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberLifestyleEventListener {
    private final LifestyleUpdateService service;

    @EventListener
    public void handle(MemberLifestyleEvent.Save event) {
        event.complete(service.saveLifestyle(event.getMemberId(), event.getLifestyleIds()));
    }

    @EventListener
    public void handle(MemberLifestyleEvent.Modify event) {
        event.complete(service.modifyLifestyle(event.getRequest(), event.getMemberId()));
    }

    @EventListener
    public void handle(MemberLifestyleEvent.Exists event) {
        event.complete(service.hasLifestyle(event.getMemberId()));
    }
}
