package org.example.knockin.chat.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.dto.ChatRoomLeftEvent;
import org.example.knockin.chat.dto.ChatRoomMessageEvent;
import org.example.knockin.chat.service.impl.ChatServiceImpl;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ChatMessageEventListener {
    private final ChatServiceImpl chatService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(ChatRoomLeftEvent event) {
        chatService.sendRoomLeftMessage(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(ChatRoomMessageEvent event) {
        chatService.sendChatMessage(event);
    }
}
