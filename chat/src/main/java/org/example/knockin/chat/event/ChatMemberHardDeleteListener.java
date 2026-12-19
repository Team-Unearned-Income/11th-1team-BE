package org.example.knockin.chat.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.service.impl.ChattingRequiredServiceImpl;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatMemberHardDeleteListener {
    private final ChattingRequiredServiceImpl chattingRequiredService;

    @EventListener
    public void handle(ChatDeletionIdsQueryEvent event) {
        event.complete(chattingRequiredService.findDeletionIdsForMembers(event.getMemberIds()));
    }

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.Chats event) {
        chattingRequiredService.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
