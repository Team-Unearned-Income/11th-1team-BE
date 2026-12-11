package org.example.knockin.meta.repository;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.entity.QRegion;
import org.example.knockin.meta.event.RegionIdsQueryEvent;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
@RequiredArgsConstructor
public class RegionLookupRepository {
    private final JPAQueryFactory queryFactory;

    public List<Long> findRegionIds(List<Long> ancestorIds, String searchKeyword, boolean ignoreCase) {
        QRegion region = new QRegion("filteredRegion");
        QRegion parent = new QRegion("filteredParentRegion");
        QRegion grandParent = new QRegion("filteredGrandParentRegion");
        BooleanExpression scope = ancestorIds.isEmpty() ? null
                : region.id.in(ancestorIds).or(parent.id.in(ancestorIds))
                        .or(grandParent.id.in(ancestorIds));
        BooleanExpression keyword = null;
        if (StringUtils.hasText(searchKeyword)) {
            String text = searchKeyword;
            keyword = ignoreCase
                    ? region.name.containsIgnoreCase(text).or(parent.name.containsIgnoreCase(text))
                            .or(grandParent.name.containsIgnoreCase(text))
                    : region.name.contains(text).or(parent.name.contains(text)).or(grandParent.name.contains(text));
        }
        return queryFactory.select(region.id).from(region)
                .leftJoin(region.parent, parent).leftJoin(parent.parent, grandParent)
                .where(scope, keyword).fetch();
    }
}
