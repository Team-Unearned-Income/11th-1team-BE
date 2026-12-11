package org.example.knockin.chat.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.service.impl.ChattingScoreQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChattingScoreQueryEventListener {
    private final ChattingScoreQueryService service;

    @EventListener
    public void handle(ChattingScoreQueryEvent event) {
        event.complete(service.findScore(event.getChattingRoomId(), event.getMemberId()).map(score -> score));
    }

    @EventListener
    public void handle(ChattingScoreIdsQueryEvent event) {
        event.complete(service.findScoreIds(event.getChattingRoomId()));
    }
}
