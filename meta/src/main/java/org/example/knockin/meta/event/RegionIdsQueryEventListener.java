package org.example.knockin.meta.event;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.entity.QRegion;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class RegionIdsQueryEventListener {
    private final JPAQueryFactory queryFactory;

    @EventListener
    public void handle(RegionIdsQueryEvent event) {
        QRegion region = new QRegion("filteredRegion");
        QRegion parent = new QRegion("filteredParentRegion");
        QRegion grandParent = new QRegion("filteredGrandParentRegion");
        BooleanExpression scope = event.getAncestorIds().isEmpty() ? null
                : region.id.in(event.getAncestorIds()).or(parent.id.in(event.getAncestorIds()))
                        .or(grandParent.id.in(event.getAncestorIds()));
        BooleanExpression keyword = null;
        if (StringUtils.hasText(event.getKeyword())) {
            String text = event.getKeyword();
            keyword = event.isIgnoreCase()
                    ? region.name.containsIgnoreCase(text).or(parent.name.containsIgnoreCase(text))
                            .or(grandParent.name.containsIgnoreCase(text))
                    : region.name.contains(text).or(parent.name.contains(text)).or(grandParent.name.contains(text));
        }
        event.complete(queryFactory.select(region.id).from(region)
                .leftJoin(region.parent, parent).leftJoin(parent.parent, grandParent)
                .where(scope, keyword).fetch());
    }
}
