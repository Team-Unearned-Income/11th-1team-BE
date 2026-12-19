package org.example.knockin.member.repository.impl;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepositoryCustom;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.example.knockin.verification.entity.LoginProviderType;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import com.querydsl.core.types.Projections;

import static org.example.knockin.member.entity.QBasicInformation.basicInformation;
import static org.example.knockin.member.entity.QMember.member;

@Repository
@RequiredArgsConstructor
public class MemberRepositoryImpl implements MemberRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public Optional<Member> findMemberByProvider(String providerId, LoginProviderType providerType) {
        BooleanExpression idCondition = StringUtils.hasText(providerId) ? member.providerId.eq(providerId) : null;
        BooleanExpression typeCondition = providerType == null ? null : member.providerType.eq(providerType);
        return Optional.ofNullable(queryFactory.selectFrom(member)
                .where(idCondition, typeCondition).fetchOne());
    }

    @Override
    public Optional<Member> findByProviderId(String providerId) {
        return Optional.ofNullable(queryFactory.selectFrom(member)
                .where(member.providerId.eq(providerId)).fetchOne());
    }

    @Override
    public List<Long> findDeletionTargetIdsForUpdate(List<Long> memberIds, LocalDateTime thresholdDate) {
        if (memberIds.isEmpty()) return List.of();
        return queryFactory.select(member.id).from(member)
                .where(member.id.in(memberIds), member.isDelete.isTrue(), member.deletedAt.lt(thresholdDate))
                .orderBy(member.id.asc()).setLockMode(LockModeType.PESSIMISTIC_WRITE).fetch();
    }

    @Override
    public long deleteMembersByIds(List<Long> memberIds) {
        if (memberIds.isEmpty()) return 0;
        return queryFactory.delete(member).where(member.id.in(memberIds)).execute();
    }

    @Override
    public List<MemberWithNameRow> findAllWithNameRowById(List<Long> ids) {
        if (ids.isEmpty()) return List.of();
        return queryFactory.select(Projections.constructor(MemberWithNameRow.class,
                        member.id, basicInformation.name))
                .from(member)
                .leftJoin(basicInformation).on(basicInformation.id.eq(JPAExpressions
                        .select(basicInformation.id.max()).from(basicInformation)
                        .where(basicInformation.member.id.eq(member.id))))
                .where(member.id.in(ids)).fetch();
    }
}
