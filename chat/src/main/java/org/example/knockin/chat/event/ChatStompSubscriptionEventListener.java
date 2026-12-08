package org.example.knockin.chat.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.service.impl.ChatRoomMemberServiceImpl;
import org.example.knockin.global.auth.util.PrincipalMemberResolver;
import org.example.knockin.global.event.StompSubscriptionAuthorizationEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatStompSubscriptionEventListener {
    private final ChatStompDestinationResolver destinationResolver;
    private final PrincipalMemberResolver principalMemberResolver;
    private final ChatRoomMemberServiceImpl chatRoomMemberService;

    @EventListener
    public void authorize(StompSubscriptionAuthorizationEvent event) {
        destinationResolver.resolveChatSubscribeRoomId(event.getDestination()).ifPresent(chatRoomId -> {
            Long memberId = principalMemberResolver.resolveMemberId(event.getPrincipal());
            chatRoomMemberService.checkCanSubscribe(chatRoomId, memberId);
        });
        event.complete(true);
    }
}
