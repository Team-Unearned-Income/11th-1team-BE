package org.example.knockin.chat.repository.impl;

import static org.example.knockin.chat.entity.QChattingRequired.chattingRequired;
import static org.example.knockin.chat.entity.QChattingRoom.chattingRoom;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;

import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.entity.QChatRoomMember;
import org.example.knockin.chat.entity.QChatRoomMessage;
import org.example.knockin.chat.repository.ChattingRoomRepositoryCustom;
import org.example.knockin.chat.repository.row.ChatRoomListRow;
import org.example.knockin.mate.event.ChatRoommateStatusesQueryEvent;
import org.example.knockin.member.event.ExistingMemberIdsQueryEvent;
import org.example.knockin.member.event.MemberChatProfilesQueryEvent;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ChattingRoomRepositoryImpl implements ChattingRoomRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final ApplicationEventPublisher publisher;

    @Override
    public List<ChatRoomListRow> findListRowsByMemberId(Long memberId) {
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
        if (rows.isEmpty()) return List.of();

        List<Long> opponentIds = rows.stream().map(row -> row.get(opponentRoomMember.memberId)).distinct().toList();
        List<Long> memberIds = new ArrayList<>(opponentIds);
        memberIds.add(memberId);
        Set<Long> existingIds = new HashSet<>(new ExistingMemberIdsQueryEvent(memberIds).publish(publisher));
        if (!existingIds.contains(memberId)) return List.of();
        Map<Long, ChattingRoomBasicInfoRow> profiles = new MemberChatProfilesQueryEvent(opponentIds).publish(publisher).stream()
                .collect(Collectors.toMap(ChattingRoomBasicInfoRow::memberId, profile -> profile));
        Map<Long, ChatRoommateStatusesQueryEvent.Status> statuses = new ChatRoommateStatusesQueryEvent(rows.stream().map(row -> row.get(chattingRoom.id)).toList()).publish(publisher);
        return rows.stream().filter(row -> existingIds.contains(row.get(opponentRoomMember.memberId))).map(row -> {
            Long roomId = row.get(chattingRoom.id);
            Long opponentId = row.get(opponentRoomMember.memberId);
            ChattingRoomBasicInfoRow profile = profiles.get(opponentId);
            ChatRoommateStatusesQueryEvent.Status status = statuses.get(roomId);
            return new ChatRoomListRow(roomId, opponentId, profile == null ? null : profile.name(),
                    profile == null ? null : profile.profileImageUrl(), row.get(chattingRoom.createdAt),
                    status == null ? null : status.status(), status != null && status.roommate(),
                    row.get(latestMessage.contents), row.get(latestMessage.createdAt));
        }).toList();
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
