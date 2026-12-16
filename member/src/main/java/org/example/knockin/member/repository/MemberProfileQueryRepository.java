package org.example.knockin.member.repository;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.entity.QBasicInformation;
import org.example.knockin.member.entity.QBasicInformationFile;
import org.example.knockin.member.entity.QBlock;
import org.example.knockin.member.entity.QMember;
import org.example.knockin.member.entity.QState;
import org.example.knockin.member.repository.row.MemberBoardProfileRow;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
@RequiredArgsConstructor
public class MemberProfileQueryRepository {
    private final JPAQueryFactory queryFactory;

    public List<Long> findBoardEligibleMemberIds(Long requesterId, Gender gender) {
        QMember member = QMember.member;
        QState state = QState.state;
        QBasicInformation basic = new QBasicInformation("eligibleBasic");
        QBasicInformation latest = new QBasicInformation("eligibleLatestBasic");
        QBlock block = QBlock.block;
        BooleanExpression notBlocked = requesterId == null ? null : JPAExpressions.selectOne()
                .from(block)
                .where(block.isDeleted.isFalse(),
                        block.blocker.id.eq(requesterId).and(block.blocked.id.eq(member.id))
                                .or(block.blocked.id.eq(requesterId).and(block.blocker.id.eq(member.id))))
                .notExists();
        return queryFactory.select(member.id).distinct().from(member)
                .join(state).on(state.member.eq(member))
                .leftJoin(basic).on(basic.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.member.id.eq(member.id))))
                .where(state.states.eq(MemberState.ACTIVE), gender == null ? null : basic.gender.eq(gender), notBlocked)
                .fetch();
    }

    public List<MemberBoardProfileRow> findBoardProfiles(List<Long> memberIds) {
        if (memberIds.isEmpty()) return List.of();
        QMember member = QMember.member;
        QBasicInformation basic = QBasicInformation.basicInformation;
        QBasicInformation latest = new QBasicInformation("boardLatestBasic");
        QBasicInformationFile file = QBasicInformationFile.basicInformationFile;
        QBasicInformationFile latestFile = new QBasicInformationFile("boardLatestFile");
        return queryFactory.select(Projections.constructor(MemberBoardProfileRow.class,
                        member.id, basic.name, file.fileId, basic.birth, basic.gender))
                .from(member)
                .leftJoin(basic).on(basic.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.member.id.eq(member.id))))
                .leftJoin(file).on(file.id.eq(JPAExpressions.select(latestFile.id.max()).from(latestFile)
                        .where(latestFile.basicInformation.id.eq(basic.id))))
                .where(member.id.in(memberIds))
                .fetch();
    }

    public List<BoMemberListDto.Response.MemberInfo> findBackOfficeMemberRows(
            Pageable pageable, BoMemberListDto.Request request, List<Long> memberIds) {
        QMember member = QMember.member;
        QBasicInformation basic = QBasicInformation.basicInformation;
        QBasicInformation latest = new QBasicInformation("latestMemberBasic");
        QState state = QState.state;
        return queryFactory.select(Projections.fields(BoMemberListDto.Response.MemberInfo.class,
                        member.id, basic.name, basic.email, member.createdAt, member.role, state.states.as("state")))
                .from(member)
                .leftJoin(basic).on(basic.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.member.id.eq(member.id))))
                .leftJoin(state).on(state.member.eq(member))
                .where(StringUtils.hasText(request.getSearchName()) ? basic.name.contains(request.getSearchName()) : null,
                        request.getSearchState() == null ? null : state.states.eq(request.getSearchState()),
                        memberIds == null ? null : member.id.in(memberIds))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }

    public Optional<BoMemberDetailDto.Response> findBackOfficeMemberDetail(Long memberId) {
        QMember member = QMember.member;
        QBasicInformation basic = QBasicInformation.basicInformation;
        QBasicInformation latest = new QBasicInformation("latestMemberBasicDetail");
        QState state = QState.state;
        BoMemberDetailDto.Response row = queryFactory
                .select(Projections.fields(BoMemberDetailDto.Response.class,
                        member.id, basic.name, basic.email, member.createdAt, member.role,
                        basic.gender, basic.birth, state.states.as("state")))
                .from(member)
                .leftJoin(basic).on(basic.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.member.id.eq(member.id))))
                .leftJoin(state).on(state.member.eq(member))
                .where(member.id.eq(memberId))
                .fetchOne();
        return Optional.ofNullable(row);
    }
}
