package org.example.knockin.support;

import com.querydsl.jpa.impl.JPAQueryFactory;
import org.example.knockin.board.event.BoardChatQueryEventListener;
import org.example.knockin.board.repository.RoommateBoardRepository;
import org.example.knockin.board.service.RoommateBoardService;
import org.example.knockin.board.service.impl.RoommateBoardServiceImpl;
import org.example.knockin.chat.service.impl.ChatRoomMessageServiceImpl;
import org.example.knockin.chat.service.impl.ChattingRequiredServiceImpl;
import org.example.knockin.chat.service.impl.ChattingRoomServiceImpl;
import org.example.knockin.life.event.LifeChatQueryEventListener;
import org.example.knockin.life.repository.MemberLifePatternLogRepository;
import org.example.knockin.life.repository.PreferenceConditionLogRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightLogRepository;
import org.example.knockin.life.service.impl.LifeChatQueryService;
import org.example.knockin.mate.event.ChatRoommateEventListener;
import org.example.knockin.mate.service.impl.ChatRoommateQueryService;
import org.example.knockin.mate.service.impl.RoommateMatchingRequiredServiceImpl;
import org.example.knockin.member.event.MemberChatQueryEventListener;
import org.example.knockin.member.event.MemberCompositeQueryEventListener;
import org.example.knockin.member.repository.MemberCompositeQueryRepository;
import org.example.knockin.member.service.MemberCompositeQueryService;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.example.knockin.member.service.impl.MemberChatQueryService;
import org.example.knockin.meta.event.ChatFileEventListener;
import org.example.knockin.meta.event.FileMetadataQueryEventListener;
import org.example.knockin.meta.repository.FileRepository;
import org.example.knockin.meta.service.impl.ChatFileService;
import org.example.knockin.meta.service.impl.FileMetadataQueryService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@TestConfiguration
@Import({ChatRoomMessageServiceImpl.class, ChattingRequiredServiceImpl.class, ChattingRoomServiceImpl.class,
        MemberChatQueryEventListener.class, MemberChatQueryService.class, BasicInformationServiceImpl.class,
        MemberCompositeQueryEventListener.class, MemberCompositeQueryService.class,
        MemberCompositeQueryRepository.class,
        FileMetadataQueryEventListener.class, FileMetadataQueryService.class,
        BoardChatQueryEventListener.class, ChatRoommateEventListener.class, ChatRoommateQueryService.class,
        RoommateMatchingRequiredServiceImpl.class})
public class ChatRepositoryEventConfiguration {
    @Bean
    RoommateBoardService roommateBoardService(RoommateBoardRepository boards, ApplicationEventPublisher publisher) {
        return new RoommateBoardServiceImpl(boards, null, null, null, null, null, publisher);
    }

    @Bean
    ChatFileEventListener chatFileEvents(FileRepository files) {
        return new ChatFileEventListener(new ChatFileService(null, files));
    }

    @Bean
    LifeChatQueryEventListener lifeChatEvents(MemberLifePatternLogRepository lifestyle,
            PreferenceConditionLogRepository preference, PreferenceConditionWeightLogRepository weight,
            JPAQueryFactory queryFactory) {
        return new LifeChatQueryEventListener(new LifeChatQueryService(null, lifestyle, preference, weight, null, null));
    }
}
