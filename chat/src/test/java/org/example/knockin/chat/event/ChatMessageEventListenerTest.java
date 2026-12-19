package org.example.knockin.chat.event;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.example.knockin.chat.dto.ChatRoomLeftEvent;
import org.example.knockin.chat.dto.ChatRoomMessageEvent;
import org.example.knockin.chat.dto.MessageType;
import org.example.knockin.chat.service.impl.ChatServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;

@SpringJUnitConfig(ChatMessageEventListenerTest.TestConfig.class)
@TestPropertySource(properties = "policy.chat.room-limit-per-member=10")
class ChatMessageEventListenerTest {
    @Autowired private ApplicationEventPublisher publisher;
    @Autowired private ChatServiceImpl chatService;
    @Autowired private PlatformTransactionManager transactionManager;

    @BeforeEach
    void resetService() {
        reset(chatService);
    }

    @ParameterizedTest
    @MethodSource("events")
    void sendsMessagesOnlyAfterCommit(Object event) {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            publisher.publishEvent(event);
            verifyNoInteractions(chatService);
        });

        if (event instanceof ChatRoomLeftEvent left) {
            verify(chatService).sendRoomLeftMessage(left);
        } else {
            verify(chatService).sendChatMessage((ChatRoomMessageEvent) event);
        }
    }

    @ParameterizedTest
    @MethodSource("events")
    void doesNotSendMessagesAfterRollback(Object event) {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            publisher.publishEvent(event);
            status.setRollbackOnly();
        });

        verifyNoInteractions(chatService);
    }

    @ParameterizedTest
    @MethodSource("events")
    void doesNotSendMessagesWithoutTransaction(Object event) {
        publisher.publishEvent(event);

        verifyNoInteractions(chatService);
    }

    private static Stream<Object> events() {
        return Stream.of(new ChatRoomLeftEvent(10L, LocalDateTime.now(), "left"),
                ChatRoomMessageEvent.builder().chatRoomId(10L).senderId(1L)
                        .clientMessageId("message-id").messageType(MessageType.TEXT).message("message").build());
    }

    @Configuration
    @EnableTransactionManagement
    @Import(ChatMessageEventListener.class)
    static class TestConfig {
        @Bean
        ChatServiceImpl chatService() {
            return mock(ChatServiceImpl.class);
        }

        @Bean
        PlatformTransactionManager transactionManager() {
            DriverManagerDataSource dataSource = new DriverManagerDataSource();
            dataSource.setDriverClassName("org.h2.Driver");
            dataSource.setUrl("jdbc:h2:mem:chat-message-listeners;DB_CLOSE_DELAY=-1");
            dataSource.setUsername("sa");
            return new DataSourceTransactionManager(dataSource);
        }
    }
}
