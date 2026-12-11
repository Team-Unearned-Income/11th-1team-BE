package org.example.knockin.chat.service.impl;

import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.event.ChatStompDestinationResolver;
import org.example.knockin.chat.service.impl.ChatRoomMemberServiceImpl;
import org.example.knockin.global.auth.util.PrincipalMemberResolver;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatSubscriptionService {
    private final ChatStompDestinationResolver destinationResolver;
    private final PrincipalMemberResolver principalMemberResolver;
    private final ChatRoomMemberServiceImpl chatRoomMemberService;

    public boolean authorize(String destination, Principal principal) {
        destinationResolver.resolveChatSubscribeRoomId(destination).ifPresent(chatRoomId -> {
            Long memberId = principalMemberResolver.resolveMemberId(principal);
            chatRoomMemberService.checkCanSubscribe(chatRoomId, memberId);
        });
        return true;
    }
}
