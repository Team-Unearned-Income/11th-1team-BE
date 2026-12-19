package org.example.knockin.life.repository.Impl;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.dto.BoLifeStylePatternDetailDto;
import org.example.knockin.life.dto.BoLifeStylePatternListDto;
import org.example.knockin.life.dto.MetaLifestylePatternsDto;
import org.example.knockin.life.repository.LifePatternRepositoryCustom;
import org.example.knockin.life.repository.row.LifeStylePatternQueryRow;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.querydsl.core.group.GroupBy.list;
import static com.querydsl.core.group.GroupBy.groupBy;
import static org.example.knockin.life.entity.QLifePattern.lifePattern;
import static org.example.knockin.life.entity.QLifePatternInformation.lifePatternInformation;
import static org.example.knockin.life.entity.QLifePatternFile.lifePatternFile;

@Repository
@RequiredArgsConstructor
public class LifePatternRepositoryImpl implements LifePatternRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<LifeStylePatternQueryRow> findLifeStylePatterns() {
        return jpaQueryFactory
                .select(Projections.constructor(LifeStylePatternQueryRow.class,
                        lifePattern.id,
                        lifePattern.name,
                        lifePattern.lifePatternDescription,
                        lifePattern.preferenceDescription,
                        lifePattern.sort,
                        lifePattern.dtype,
                        lifePatternFile.fileId,
                        lifePatternInformation.id,
                        lifePatternInformation.dvalue,
                        lifePatternInformation.description))
                .from(lifePattern)
                .leftJoin(lifePatternInformation).on(lifePatternInformation.lifePattern.id.eq(lifePattern.id))
                .leftJoin(lifePatternFile).on(lifePatternFile.lifePattern.eq(lifePattern))
                .where(lifePattern.isDeleted.eq(false))
                .orderBy(lifePattern.sort.asc())
                .fetch();
    }

    @Override
    public List<BoLifeStylePatternListDto.Response.PatternItem> findLifeStylePatternList(Pageable pageable) {
        return jpaQueryFactory
                .from(lifePattern)
                .leftJoin(lifePatternInformation).on(lifePatternInformation.lifePattern.id.eq(lifePattern.id))
                .where(lifePattern.isDeleted.eq(false))
                .orderBy(lifePattern.sort.asc())
                .offset(pageable.getOffset()).limit(pageable.getPageSize())
                .transform(groupBy(lifePattern.id).list(Projections.fields(BoLifeStylePatternListDto.Response.PatternItem.class,
                        lifePattern.id,
                        lifePattern.name,
                        lifePattern.sort,
                        lifePattern.dtype.as("type"),
                        list(Projections.fields(BoLifeStylePatternListDto.Response.PatternItem.DetailItem.class,
                                lifePatternInformation.dvalue.as("values"),
                                lifePatternInformation.description
                        )).as("details"))));
    }

    @Override
    public List<LifeStylePatternQueryRow> findLifeStylePattern(Long patternId) {
        return jpaQueryFactory
                .select(Projections.constructor(LifeStylePatternQueryRow.class,
                        lifePattern.id,
                        lifePattern.name,
                        lifePattern.lifePatternDescription,
                        lifePattern.preferenceDescription,
                        lifePattern.sort,
                        lifePattern.dtype,
                        lifePatternFile.fileId,
                        lifePatternInformation.id,
                        lifePatternInformation.dvalue,
                        lifePatternInformation.description))
                .from(lifePattern)
                .leftJoin(lifePatternInformation).on(lifePatternInformation.lifePattern.id.eq(lifePattern.id))
                .leftJoin(lifePatternFile).on(lifePatternFile.lifePattern.eq(lifePattern))
                .where(lifePattern.id.eq(patternId), lifePattern.isDeleted.eq(false))
                .fetch();
    }
}
