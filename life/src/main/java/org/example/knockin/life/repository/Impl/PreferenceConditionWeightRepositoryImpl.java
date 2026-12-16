package org.example.knockin.life.repository.Impl;

import static org.example.knockin.life.entity.QLifePattern.lifePattern;
import static org.example.knockin.life.entity.QPreferenceConditionWeight.preferenceConditionWeight;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.entity.QLifePatternFile;
import org.example.knockin.life.repository.PreferenceConditionWeightRepositoryCustom;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PreferenceConditionWeightRepositoryImpl implements PreferenceConditionWeightRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<MatchingPreferenceConditionWeightRow> findConditionWeightRowsByMemberId(Long memberId) {
        QLifePatternFile selectedPatternFile = new QLifePatternFile("selectedEditConditionWeightPatternFile");
        QLifePatternFile latestPatternFile = new QLifePatternFile("latestEditConditionWeightPatternFile");

        return jpaQueryFactory
                .select(Projections.constructor(
                        MatchingPreferenceConditionWeightRow.class,
                        preferenceConditionWeight.memberId,
                        preferenceConditionWeight.id,
                        lifePattern.id,
                        lifePattern.name,
                        Expressions.nullExpression(String.class),
                        selectedPatternFile.fileId
                ))
                .from(preferenceConditionWeight)
                .join(preferenceConditionWeight.lifePattern, lifePattern)
                .leftJoin(selectedPatternFile)
                .on(selectedPatternFile.id.eq(
                        JPAExpressions
                                .select(latestPatternFile.id.max())
                                .from(latestPatternFile)
                                .where(latestPatternFile.lifePattern.eq(lifePattern))
                ))
                .where(preferenceConditionWeight.memberId.eq(memberId))
                .fetch();
    }

    @Override
    public List<MatchingPreferenceConditionWeightRow> findAllPreferenceConditionWeightByMemberIdIn(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }

        QLifePatternFile selectedPatternFile = new QLifePatternFile("selectedMatchingConditionWeightPatternFile");
        QLifePatternFile latestPatternFile = new QLifePatternFile("latestMatchingConditionWeightPatternFile");

        return jpaQueryFactory
                .select(Projections.constructor(
                        MatchingPreferenceConditionWeightRow.class,
                        preferenceConditionWeight.memberId,
                        preferenceConditionWeight.id,
                        lifePattern.id,
                        lifePattern.name,
                        Expressions.nullExpression(String.class),
                        selectedPatternFile.fileId
                ))
                .from(preferenceConditionWeight)
                .join(preferenceConditionWeight.lifePattern, lifePattern)
                .leftJoin(selectedPatternFile)
                .on(selectedPatternFile.id.eq(
                        JPAExpressions
                                .select(latestPatternFile.id.max())
                                .from(latestPatternFile)
                                .where(latestPatternFile.lifePattern.eq(lifePattern))
                ))
                .where(
                        preferenceConditionWeight.memberId.in(memberIds),
                        lifePattern.isDeleted.isFalse()
                )
                .orderBy(lifePattern.sort.asc(), preferenceConditionWeight.id.asc())
                .fetch();
    }
}
