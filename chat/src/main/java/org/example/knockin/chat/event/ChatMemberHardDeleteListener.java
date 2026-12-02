package org.example.knockin.chat.event;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.repository.ChattingRequiredRepository;
import org.example.knockin.chat.service.impl.ChattingRequiredServiceImpl;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ChatMemberHardDeleteListener {
    private final ChattingRequiredRepository chattingRequiredRepository;
    private final ChattingRequiredServiceImpl chattingRequiredService;

    @EventListener
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public void handle(ChatDeletionIdsQueryEvent event) {
        List<Long> requestIds = chattingRequiredRepository.findIdsForMembers(event.getMemberIds());
        event.complete(new ChatDeletionIdsQueryEvent.Ids(requestIds,
                chattingRequiredRepository.findRoomIdsByRequestIds(requestIds),
                chattingRequiredRepository.findScoreIdsByRequestIds(requestIds)));
    }

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.Chats event) {
        chattingRequiredService.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
