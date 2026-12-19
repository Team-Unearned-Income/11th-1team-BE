package org.example.knockin.chat.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.dto.ChatSocketResponse;
import org.example.knockin.chat.dto.EventType;
import org.example.knockin.chat.entity.ChatRoomMember;
import org.example.knockin.chat.service.impl.ChatRoomMemberServiceImpl;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoommateRequestChatService {
    private final ChatRoomMemberServiceImpl chatRoomMemberService;
    private final SimpMessageSendingOperations messagingTemplate;

    @Transactional(readOnly = true)
    public Long findPartner(Long chatRoomId, Long memberId) {
        ChatRoomMember me = chatRoomMemberService.findActiveMemberByRoomIdAndMemberId(chatRoomId, memberId);
        return chatRoomMemberService.findPartnerMemberId(me, me.getChattingRoom().getId());
    }

    public void sendRequestMessage(Long chatRoomId, Object response) {
        messagingTemplate.convertAndSend("/sub/chats/" + chatRoomId,
                ChatSocketResponse.of(EventType.ROOMMATE_REQUEST, chatRoomId, response));
    }
}
