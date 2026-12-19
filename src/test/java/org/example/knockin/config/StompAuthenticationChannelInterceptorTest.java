package org.example.knockin.config;

import org.example.knockin.chat.service.impl.ChatSubscriptionService;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.example.knockin.chat.event.ChatStompDestinationResolver;
import org.example.knockin.chat.event.ChatStompSubscriptionEventListener;
import org.example.knockin.chat.exception.ChattingErrorCode;
import org.example.knockin.chat.service.impl.ChatRoomMemberServiceImpl;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.global.auth.util.PrincipalMemberResolver;
import org.example.knockin.global.auth.util.TokenProvider;
import org.example.knockin.global.config.StompAuthenticationChannelInterceptor;
import org.example.knockin.global.config.StompErrorHandler;
import org.example.knockin.global.exception.AuthErrorCode;
import org.example.knockin.global.exception.AuthException;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig({
        StompAuthenticationChannelInterceptor.class, StompErrorHandler.class, PrincipalMemberResolver.class,
        ChatStompDestinationResolver.class, ChatStompSubscriptionEventListener.class, ChatSubscriptionService.class
})
@DisplayName("STOMP 인증 채널 인터셉터")
class StompAuthenticationChannelInterceptorTest {

    @MockitoBean
    private TokenProvider tokenProvider;

    @MockitoBean
    private ChatRoomMemberServiceImpl chatRoomMemberService;

    @Autowired
    private StompAuthenticationChannelInterceptor interceptor;

    @Autowired
    private StompErrorHandler errorHandler;

    @Test
    @DisplayName("활성 채팅방 멤버가 채팅방을 구독하면 구독을 허용한다")
    void preSendAllowsActiveMemberToSubscribeChatRoom() {
        // Given
        Long chatRoomId = 10L;
        Long memberId = 1L;
        String destination = "/sub/chats/10";
        Authentication authentication = authentication(memberId);
        Message<byte[]> message = subscribeMessage(destination, authentication);
        // When
        Message<?> result = interceptor.preSend(message, null);

        // Then
        verify(chatRoomMemberService).checkCanSubscribe(chatRoomId, memberId);
        assertThat(result).isSameAs(message);
    }

    @Test
    @DisplayName("활성 채팅방 멤버가 아니면 채팅방 구독을 거부한다")
    void preSendRejectsSubscribeWhenMemberIsNotActiveChatRoomMember() {
        // Given
        Long chatRoomId = 10L;
        Long memberId = 1L;
        String destination = "/sub/chats/10";
        Authentication authentication = authentication(memberId);
        Message<byte[]> message = subscribeMessage(destination, authentication);
        doThrow(new BusinessException(ChattingErrorCode.ROOM_ACCESS_DENIED))
                .when(chatRoomMemberService)
                .checkCanSubscribe(chatRoomId, memberId);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> interceptor.preSend(message, null));
        assertThat(exception.getErrorCode()).isEqualTo(ChattingErrorCode.ROOM_ACCESS_DENIED);

        Message<byte[]> error = errorHandler.handleClientMessageProcessingError(message, exception);
        assertThat(StompHeaderAccessor.wrap(error).getCommand()).isEqualTo(StompCommand.ERROR);
        assertThat(new String(error.getPayload(), StandardCharsets.UTF_8))
                .contains("\"status\":403", "\"codeNo\":9006", "\"code\":\"ROOM_ACCESS_DENIED\"");
    }

    @Test
    @DisplayName("채팅방 구독 경로가 아니면 채팅방 멤버 검증을 수행하지 않는다")
    void preSendSkipsChatRoomMemberCheckForOtherSubscriptionDestination() {
        // Given
        String destination = "/sub/alarms";
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated("member", null, List.of());
        Message<byte[]> message = subscribeMessage(destination, authentication);

        // When
        Message<?> result = interceptor.preSend(message, null);

        // Then
        verifyNoInteractions(chatRoomMemberService);
        assertThat(result).isSameAs(message);
    }

    @Test
    void preSendRejectsAnExpiredSubscriptionBeforeCheckingTheDestination() {
        Message<byte[]> message = subscribeMessage("/sub/chats/invalid", authentication(1L), new Date(0));

        assertThatThrownBy(() -> interceptor.preSend(message, null))
                .isInstanceOfSatisfying(AuthException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(AuthErrorCode.TOKEN_EXPIRED));
        verifyNoInteractions(chatRoomMemberService);
    }

    @Test
    void preSendRejectsSubscriptionWhenAuthorizationListenerIsMissing() {
        var interceptorWithoutListener = new StompAuthenticationChannelInterceptor(tokenProvider, event -> {});
        Message<byte[]> message = subscribeMessage("/sub/chats/10", authentication(1L));

        assertThatThrownBy(() -> interceptorWithoutListener.preSend(message, null))
                .isInstanceOf(IllegalStateException.class);
    }

    private Message<byte[]> subscribeMessage(String destination, Authentication authentication) {
        return subscribeMessage(destination, authentication, new Date(System.currentTimeMillis() + 60_000));
    }

    private Message<byte[]> subscribeMessage(String destination, Authentication authentication, Date expiresAt) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        accessor.setDestination(destination);
        accessor.setUser(authentication);
        accessor.setSessionAttributes(Map.of(StompAuthenticationChannelInterceptor.TOKEN_EXPIRES_AT_SESSION_KEY, expiresAt));
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }

    private Authentication authentication(Long memberId) {
        MemberPrincipalDto member = new MemberPrincipalDto(memberId, "provider-id", LoginProviderType.KAKAO, MemberRole.USER);
        PrincipalDetails details = new PrincipalDetails(member);
        return new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
    }
}
