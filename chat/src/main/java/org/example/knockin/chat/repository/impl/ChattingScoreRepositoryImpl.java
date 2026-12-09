package org.example.knockin.chat.repository.impl;

import static org.example.knockin.chat.entity.QChattingRoom.chattingRoom;
import static org.example.knockin.chat.entity.QChattingScore.chattingScore;

import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.entity.ChattingScore;
import org.example.knockin.chat.repository.ChattingScoreRepositoryCustom;
import org.example.knockin.life.event.MemberLifeLogDegreeIdsQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ChattingScoreRepositoryImpl implements ChattingScoreRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final ApplicationEventPublisher publisher;

    @Override
    public Optional<ChattingScore> findByChattingRoomIdAndMemberId(Long chattingRoomId, Long memberId) {
        List<Long> degreeIds = new MemberLifeLogDegreeIdsQueryEvent(memberId).publish(publisher);
        if (degreeIds.isEmpty()) return Optional.empty();
        return Optional.ofNullable(jpaQueryFactory.selectFrom(chattingScore)
                .where(chattingScore.chattingRequired.id.in(
                                JPAExpressions.select(chattingRoom.chattingRequired.id).from(chattingRoom)
                                        .where(chattingRoom.id.eq(chattingRoomId))),
                        chattingScore.memberLifePatternLogDegreeId.in(degreeIds))
                .fetchOne());
    }

    @Override
    public List<ChattingScore> findByChattingRoomId(Long chattingRoomId) {
        return jpaQueryFactory.selectFrom(chattingScore)
                .where(chattingScore.chattingRequired.id.in(
                        JPAExpressions.select(chattingRoom.chattingRequired.id)
                                .from(chattingRoom)
                                .where(chattingRoom.id.eq(chattingRoomId))))
                .fetch();
    }

    @Override
    public Optional<ChattingScore> findOneByChattingRequiredIdAndMemberId(Long chattingRequiredId, Long memberId) {
        List<Long> degreeIds = new MemberLifeLogDegreeIdsQueryEvent(memberId).publish(publisher);
        if (degreeIds.isEmpty()) return Optional.empty();
        return Optional.ofNullable(
                jpaQueryFactory
                        .selectFrom(chattingScore)
                        .where(
                                chattingScore.chattingRequired.id.eq(chattingRequiredId),
                                chattingScore.memberLifePatternLogDegreeId.in(degreeIds)
                        )
                        .fetchOne()
        );
    }
}
