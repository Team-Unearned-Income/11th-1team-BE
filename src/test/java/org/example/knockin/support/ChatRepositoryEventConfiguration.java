package org.example.knockin.support;

import com.querydsl.jpa.impl.JPAQueryFactory;
import org.example.knockin.board.event.BoardChatQueryEventListener;
import org.example.knockin.life.event.LifeChatQueryEventListener;
import org.example.knockin.life.repository.MemberLifePatternLogRepository;
import org.example.knockin.life.repository.PreferenceConditionLogRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightLogRepository;
import org.example.knockin.mate.event.ChatRoommateEventListener;
import org.example.knockin.mate.service.impl.RoommateMatchingRequiredServiceImpl;
import org.example.knockin.member.event.MemberChatQueryEventListener;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.example.knockin.meta.event.ChatFileEventListener;
import org.example.knockin.meta.repository.FileRepository;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@TestConfiguration
@Import({MemberChatQueryEventListener.class, BasicInformationServiceImpl.class,
        BoardChatQueryEventListener.class, ChatRoommateEventListener.class,
        RoommateMatchingRequiredServiceImpl.class})
public class ChatRepositoryEventConfiguration {
    @Bean
    ChatFileEventListener chatFileEvents(FileRepository files) {
        return new ChatFileEventListener(null, files);
    }

    @Bean
    LifeChatQueryEventListener lifeChatEvents(MemberLifePatternLogRepository lifestyle,
            PreferenceConditionLogRepository preference, PreferenceConditionWeightLogRepository weight,
            JPAQueryFactory queryFactory) {
        return new LifeChatQueryEventListener(null, lifestyle, preference, weight, queryFactory, null, null);
    }
}
