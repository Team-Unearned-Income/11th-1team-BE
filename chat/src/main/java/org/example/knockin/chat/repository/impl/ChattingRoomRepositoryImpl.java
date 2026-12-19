package org.example.knockin.chat.repository.impl;

import static org.example.knockin.chat.entity.QChattingRequired.chattingRequired;
import static org.example.knockin.chat.entity.QChattingRoom.chattingRoom;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.entity.QChatRoomMember;
import org.example.knockin.chat.entity.QChatRoomMessage;
import org.example.knockin.chat.repository.ChattingRoomRepositoryCustom;
import org.example.knockin.chat.repository.row.ChatRoomSourceRow;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ChattingRoomRepositoryImpl implements ChattingRoomRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<ChatRoomSourceRow> findSourceRowsByMemberId(Long memberId) {
        QChatRoomMember viewerRoomMember = new QChatRoomMember("viewerRoomMember");
        QChatRoomMember opponentRoomMember = new QChatRoomMember("opponentRoomMember");
        QChatRoomMessage latestMessage = new QChatRoomMessage("latestMessage");
        QChatRoomMessage latestMessageSub = new QChatRoomMessage("latestMessageSub");
        List<Tuple> rows = jpaQueryFactory.select(chattingRoom.id, opponentRoomMember.memberId,
                        chattingRoom.createdAt, latestMessage.contents, latestMessage.createdAt)
                .from(chattingRoom)
                .join(chattingRoom.chattingRequired, chattingRequired)
                .join(viewerRoomMember).on(viewerRoomMember.chattingRoom.eq(chattingRoom),
                        viewerRoomMember.memberId.eq(memberId), viewerRoomMember.isLeft.isFalse())
                .join(opponentRoomMember).on(opponentRoomMember.chattingRoom.eq(chattingRoom),
                        opponentRoomMember.memberId.ne(memberId))
                .leftJoin(latestMessage).on(latestMessage.id.eq(JPAExpressions.select(latestMessageSub.id.max())
                        .from(latestMessageSub).where(latestMessageSub.chattingRoom.eq(chattingRoom))))
                .orderBy(latestMessage.createdAt.coalesce(chattingRoom.createdAt).desc(), chattingRoom.id.desc())
                .fetch();
        return rows.stream().map(row -> new ChatRoomSourceRow(row.get(chattingRoom.id),
                row.get(opponentRoomMember.memberId), row.get(chattingRoom.createdAt),
                row.get(latestMessage.contents), row.get(latestMessage.createdAt))).toList();
    }

    @Override
    public boolean existsActiveRoomBetweenMembers(Long memberAId, Long memberBId) {
        QChatRoomMember memberA = new QChatRoomMember("memberA");
        QChatRoomMember memberB = new QChatRoomMember("memberB");

        Integer result = jpaQueryFactory
                .selectOne()
                .from(memberA)
                .join(memberB)
                .on(
                        memberB.chattingRoom.eq(memberA.chattingRoom),
                        memberB.memberId.eq(memberBId),
                        memberB.isLeft.isFalse()
                )
                .where(
                        memberA.memberId.eq(memberAId),
                        memberA.isLeft.isFalse()
                )
                .fetchFirst();

        return result != null;
    }

    @Override
    public long countActiveRoomsByMemberId(Long memberId) {
        QChatRoomMember roomMember = new QChatRoomMember("roomMember");

        Long count = jpaQueryFactory
                .select(roomMember.chattingRoom.id.countDistinct())
                .from(roomMember)
                .where(
                        roomMember.memberId.eq(memberId),
                        roomMember.isLeft.isFalse()
                )
                .fetchOne();

        return count == null ? 0 : count;
    }
}
