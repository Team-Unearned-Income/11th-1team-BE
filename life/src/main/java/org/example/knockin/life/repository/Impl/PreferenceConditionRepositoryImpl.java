package org.example.knockin.life.repository.Impl;

import static org.example.knockin.life.entity.QLifePattern.lifePattern;
import static org.example.knockin.life.entity.QLifePatternInformation.lifePatternInformation;
import static org.example.knockin.life.entity.QPreferenceCondition.preferenceCondition;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.entity.QLifePatternFile;
import org.example.knockin.life.repository.PreferenceConditionRepositoryCustom;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PreferenceConditionRepositoryImpl implements PreferenceConditionRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<MatchingPreferenceConditionRow> findConditionRowsByMemberId(Long memberId) {
        QLifePatternFile selectedPatternFile = new QLifePatternFile("selectedEditConditionPatternFile");
        QLifePatternFile latestPatternFile = new QLifePatternFile("latestEditConditionPatternFile");

        return jpaQueryFactory
                .select(Projections.constructor(
                        MatchingPreferenceConditionRow.class,
                        preferenceCondition.memberId,
                        preferenceCondition.id,
                        lifePattern.id,
                        lifePatternInformation.id,
                        lifePattern.name,
                        lifePatternInformation.dvalue,
                        lifePatternInformation.description,
                        lifePattern.dtype,
                        Expressions.nullExpression(String.class),
                        selectedPatternFile.fileId
                ))
                .from(preferenceCondition)
                .join(preferenceCondition.lifePatternInformation, lifePatternInformation)
                .join(lifePatternInformation.lifePattern, lifePattern)
                .leftJoin(selectedPatternFile)
                .on(selectedPatternFile.id.eq(
                        JPAExpressions
                                .select(latestPatternFile.id.max())
                                .from(latestPatternFile)
                                .where(latestPatternFile.lifePattern.eq(lifePattern))
                ))
                .where(preferenceCondition.memberId.eq(memberId))
                .fetch();
    }

    @Override
    public List<MatchingPreferenceConditionRow> findAllPreferenceConditionByMemberIdIn(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }

        QLifePatternFile selectedPatternFile = new QLifePatternFile("selectedMatchingConditionPatternFile");
        QLifePatternFile latestPatternFile = new QLifePatternFile("latestMatchingConditionPatternFile");

        return jpaQueryFactory
                .select(Projections.constructor(
                        MatchingPreferenceConditionRow.class,
                        preferenceCondition.memberId,
                        preferenceCondition.id,
                        lifePattern.id,
                        lifePatternInformation.id,
                        lifePattern.name,
                        lifePatternInformation.dvalue,
                        lifePatternInformation.description,
                        lifePattern.dtype,
                        Expressions.nullExpression(String.class),
                        selectedPatternFile.fileId
                ))
                .from(preferenceCondition)
                .join(preferenceCondition.lifePatternInformation, lifePatternInformation)
                .join(lifePatternInformation.lifePattern, lifePattern)
                .leftJoin(selectedPatternFile)
                .on(selectedPatternFile.id.eq(
                        JPAExpressions
                                .select(latestPatternFile.id.max())
                                .from(latestPatternFile)
                                .where(latestPatternFile.lifePattern.eq(lifePattern))
                ))
                .where(
                        preferenceCondition.memberId.in(memberIds),
                        lifePattern.isDeleted.isFalse()
                )
                .orderBy(lifePattern.sort.asc(), preferenceCondition.id.asc())
                .fetch();
    }

    @Override
    public List<Long> findLifeInformationIdByMemberId(Long memberId) {
        return jpaQueryFactory
                .select(lifePatternInformation.id)
                .distinct()
                .from(preferenceCondition)
                .join(preferenceCondition.lifePatternInformation, lifePatternInformation)
                .where(preferenceCondition.memberId.eq(memberId))
                .fetch();
    }
}
