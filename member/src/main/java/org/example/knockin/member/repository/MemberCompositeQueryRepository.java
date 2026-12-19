package org.example.knockin.member.repository;

import static org.example.knockin.member.entity.QBasicInformation.basicInformation;
import static org.example.knockin.member.entity.QBasicInformationFile.basicInformationFile;
import static org.example.knockin.member.entity.QBlock.block;
import static org.example.knockin.member.entity.QMember.member;
import static org.example.knockin.member.entity.QMemberInterest.memberInterest;
import static org.example.knockin.member.entity.QMemberPrivacy.memberPrivacy;
import static org.example.knockin.member.entity.QState.state;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.entity.MemberPrivacyType;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.entity.QBasicInformation;
import org.example.knockin.member.entity.QBasicInformationFile;
import org.example.knockin.member.repository.row.MemberCompositeCandidateRow;
import org.example.knockin.member.repository.row.MemberCompositeLoginRow;
import org.example.knockin.member.repository.row.MemberCompositeProfileRow;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class MemberCompositeQueryRepository {
    private final JPAQueryFactory queryFactory;

    public Optional<MemberCompositeLoginRow> findLoginBase(Long memberId) {
        QBasicInformation latestBasicInformation = new QBasicInformation("latestLoginBasicInformation");
        MemberCompositeLoginRow row = queryFactory
                .select(Projections.constructor(MemberCompositeLoginRow.class,
                        member.id,
                        basicInformation.name,
                        member.isDelete,
                        state.states.eq(MemberState.ACTIVE).coalesce(false),
                        state.rejectReason,
                        JPAExpressions.selectOne().from(basicInformation)
                                .where(basicInformation.member.eq(member)).exists()))
                .from(member)
                .leftJoin(state).on(state.member.eq(member))
                .leftJoin(basicInformation).on(basicInformation.id.eq(
                        JPAExpressions.select(latestBasicInformation.id.max())
                                .from(latestBasicInformation)
                                .where(latestBasicInformation.member.eq(member))))
                .where(member.id.eq(memberId))
                .fetchFirst();
        return Optional.ofNullable(row);
    }

    public Optional<MemberCompositeProfileRow> findProfileInfo(Long memberId) {
        QBasicInformation latestBasicInformation = new QBasicInformation("latestProfileBasicInformation");
        QBasicInformationFile latestImage = new QBasicInformationFile("latestProfileImage");
        MemberCompositeProfileRow row = queryFactory
                .select(Projections.constructor(MemberCompositeProfileRow.class,
                        basicInformation.gender,
                        basicInformation.name,
                        basicInformation.email,
                        basicInformation.birth,
                        basicInformationFile.fileId,
                        memberPrivacy.type))
                .from(member)
                .leftJoin(basicInformation).on(basicInformation.id.eq(
                        JPAExpressions.select(latestBasicInformation.id.max()).from(latestBasicInformation)
                                .where(latestBasicInformation.member.eq(member))))
                .leftJoin(basicInformationFile).on(basicInformationFile.id.eq(
                        JPAExpressions.select(latestImage.id.max()).from(latestImage)
                                .where(latestImage.basicInformation.eq(basicInformation))))
                .leftJoin(memberPrivacy).on(memberPrivacy.member.eq(member))
                .where(member.id.eq(memberId))
                .fetchFirst();
        return Optional.ofNullable(row);
    }

    public List<Long> findMatchingCandidateIds(
            List<Long> excludedMemberIds, Long likedByMemberId, Long requesterId,
            int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return queryFactory
                .select(member.id)
                .from(member)
                .join(state).on(state.member.eq(member))
                .join(memberPrivacy).on(memberPrivacy.member.eq(member))
                .where(member.isDelete.isFalse(), state.states.eq(MemberState.ACTIVE),
                        memberPrivacy.type.eq(MemberPrivacyType.PUBLIC),
                        memberIdNotIn(excludedMemberIds), likedBy(likedByMemberId), notBlockedBetween(requesterId))
                .orderBy(Expressions.numberTemplate(Double.class, "function('random')").asc())
                .limit(limit)
                .fetch();
    }

    public List<MemberCompositeCandidateRow> findMatchingCandidates(
            List<Long> selectedMemberIds, List<Long> excludedMemberIds, Long likedByMemberId,
            Long requesterId) {
        if (selectedMemberIds == null || selectedMemberIds.isEmpty()) {
            return List.of();
        }
        QBasicInformation latestBasicInformation = new QBasicInformation("latestCandidateBasicInformation");
        QBasicInformationFile latestImage = new QBasicInformationFile("latestCandidateImage");
        return queryFactory
                .select(Projections.constructor(MemberCompositeCandidateRow.class,
                        member.id,
                        basicInformationFile.fileId,
                        basicInformation.name,
                        basicInformation.birth,
                        basicInformation.gender))
                .from(member)
                .join(state).on(state.member.eq(member))
                .join(memberPrivacy).on(memberPrivacy.member.eq(member))
                .leftJoin(basicInformation).on(basicInformation.id.eq(
                        JPAExpressions.select(latestBasicInformation.id.max()).from(latestBasicInformation)
                                .where(latestBasicInformation.member.eq(member))))
                .leftJoin(basicInformationFile).on(basicInformationFile.id.eq(
                        JPAExpressions.select(latestImage.id.max()).from(latestImage)
                                .where(latestImage.basicInformation.eq(basicInformation))))
                .where(member.isDelete.isFalse(), state.states.eq(MemberState.ACTIVE),
                        memberPrivacy.type.eq(MemberPrivacyType.PUBLIC),
                        member.id.in(selectedMemberIds), memberIdNotIn(excludedMemberIds),
                        likedBy(likedByMemberId), notBlockedBetween(requesterId))
                .fetch();
    }

    public Optional<MemberCompositeCandidateRow> findMatchingCandidate(Long memberId) {
        QBasicInformation latestBasicInformation = new QBasicInformation("latestCandidateBasicInformationById");
        QBasicInformationFile latestImage = new QBasicInformationFile("latestCandidateImageById");
        MemberCompositeCandidateRow row = queryFactory
                .select(Projections.constructor(MemberCompositeCandidateRow.class,
                        member.id,
                        basicInformationFile.fileId,
                        basicInformation.name,
                        basicInformation.birth,
                        basicInformation.gender))
                .from(member)
                .join(memberPrivacy).on(memberPrivacy.member.eq(member))
                .leftJoin(basicInformation).on(basicInformation.id.eq(
                        JPAExpressions.select(latestBasicInformation.id.max()).from(latestBasicInformation)
                                .where(latestBasicInformation.member.eq(member))))
                .leftJoin(basicInformationFile).on(basicInformationFile.id.eq(
                        JPAExpressions.select(latestImage.id.max()).from(latestImage)
                                .where(latestImage.basicInformation.eq(basicInformation))))
                .where(member.id.eq(memberId), member.isDelete.isFalse(),
                        memberPrivacy.type.eq(MemberPrivacyType.PUBLIC))
                .fetchFirst();
        return Optional.ofNullable(row);
    }

    public List<MemberCompositeCandidateRow> findChatProfiles(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }
        QBasicInformation latestBasicInformation = new QBasicInformation("latestChatBasicInformation");
        QBasicInformationFile latestImage = new QBasicInformationFile("latestChatImage");
        return queryFactory
                .select(Projections.constructor(MemberCompositeCandidateRow.class,
                        member.id,
                        basicInformationFile.fileId,
                        basicInformation.name,
                        basicInformation.birth,
                        basicInformation.gender))
                .from(member)
                .join(basicInformation).on(basicInformation.id.eq(
                        JPAExpressions.select(latestBasicInformation.id.max()).from(latestBasicInformation)
                                .where(latestBasicInformation.member.eq(member))))
                .leftJoin(basicInformationFile).on(basicInformationFile.id.eq(
                        JPAExpressions.select(latestImage.id.max()).from(latestImage)
                                .where(latestImage.basicInformation.eq(basicInformation))))
                .where(member.id.in(memberIds))
                .orderBy(basicInformation.id.desc())
                .fetch();
    }

    private BooleanExpression likedBy(Long likedByMemberId) {
        if (likedByMemberId == null) {
            return null;
        }
        return JPAExpressions.selectOne().from(memberInterest)
                .where(memberInterest.sender.id.eq(likedByMemberId),
                        memberInterest.receiver.id.eq(member.id), memberInterest.isDeleted.isFalse())
                .exists();
    }

    private BooleanExpression memberIdNotIn(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return null;
        }
        List<Long> ids = memberIds.stream().filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? null : member.id.notIn(ids);
    }

    private BooleanExpression notBlockedBetween(Long requesterId) {
        if (requesterId == null) {
            return null;
        }
        return JPAExpressions.selectOne().from(block)
                .where(block.isDeleted.isFalse(), block.blocker.id.eq(requesterId), block.blocked.id.eq(member.id))
                .notExists()
                .and(JPAExpressions.selectOne().from(block)
                        .where(block.isDeleted.isFalse(), block.blocked.id.eq(requesterId), block.blocker.id.eq(member.id))
                        .notExists());
    }
}
