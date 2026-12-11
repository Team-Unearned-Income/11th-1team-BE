package org.example.knockin.chat.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.service.impl.RoommateRequestChatService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoommateRequestChatEventListener {
    private final RoommateRequestChatService service;

    @EventListener
    public void handle(ChatRoomPartnerQueryEvent event) {
        event.complete(service.findPartner(event.getChatRoomId(), event.getMemberId()));
    }

    @EventListener
    public void handle(RoommateRequestMessageEvent<?> event) {
        service.sendRequestMessage(event.getChatRoomId(), event.getResponse());
        event.complete();
    }
}
