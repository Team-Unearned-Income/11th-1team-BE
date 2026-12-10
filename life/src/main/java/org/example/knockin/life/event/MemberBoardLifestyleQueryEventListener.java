package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.BoardLifestyleQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberBoardLifestyleQueryEventListener {
    private final BoardLifestyleQueryService service;

    @EventListener
    public void handle(MemberBoardLifestyleQueryEvent event) {
        event.complete(service.findDetails(event.getMemberId(), event.isEditForm()));
    }
}
