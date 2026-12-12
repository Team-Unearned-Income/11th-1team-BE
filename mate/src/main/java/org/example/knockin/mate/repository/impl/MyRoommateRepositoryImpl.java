package org.example.knockin.mate.repository.impl;

import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.repository.MyRoommateRepositoryCustom;
import org.springframework.stereotype.Repository;

import static org.example.knockin.mate.entity.QMyRoommate.myRoommate;
import static org.example.knockin.mate.entity.QRoommateMatchingRequired.roommateMatchingRequired;

@Repository
@RequiredArgsConstructor
public class MyRoommateRepositoryImpl implements MyRoommateRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<Long> findActiveChatRoomIds(List<Long> chatRoomIds) {
        return jpaQueryFactory
                .select(roommateMatchingRequired.chattingRoomId)
                .from(myRoommate)
                .join(myRoommate.roommateMatchingRequired, roommateMatchingRequired)
                .where(
                        myRoommate.isDeleted.isFalse(),
                        roommateMatchingRequired.chattingRoomId.in(chatRoomIds)
                )
                .fetch();
    }

    @Override
    public boolean isExistRoomMate(Long memberId) {
        Integer fetchOne = jpaQueryFactory.selectOne().from(myRoommate)
                .join(myRoommate.roommateMatchingRequired, roommateMatchingRequired)
                .where(
                        roommateMatchingRequired.requesteeId.eq(memberId).or(roommateMatchingRequired.requesterId.eq(memberId)),
                        myRoommate.isDeleted.isFalse()
                )
                .fetchFirst();

        return fetchOne != null;
    }

    @Override
    public Optional<MyRoommate> findWithRequiredByMemberId(Long memberId) {
        return Optional.ofNullable(
                jpaQueryFactory
                        .select(myRoommate)
                        .from(myRoommate)
                        .join(myRoommate.roommateMatchingRequired, roommateMatchingRequired).fetchJoin()
                        .where(
                                roommateMatchingRequired.requesteeId.eq(memberId)
                                        .or(roommateMatchingRequired.requesterId.eq(memberId)),
                                myRoommate.isDeleted.isFalse()
                        )
                        .fetchFirst()
        );
    }

}
