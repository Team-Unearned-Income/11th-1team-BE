package org.example.knockin.room.repository.impl;

import static org.example.knockin.room.entity.QOfferRoomType.offerRoomType;
import static org.example.knockin.room.entity.QRoomOfferProfile.roomOfferProfile;
import static org.example.knockin.room.entity.QRoomType.roomType;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.room.entity.QOfferRoomType;
import org.example.knockin.room.entity.QRoomProfile;
import org.example.knockin.room.repository.RoomOfferProfileRepositoryCustom;
import org.example.knockin.room.repository.row.MatchingOfferProfileRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoomOfferProfileRepositoryImpl implements RoomOfferProfileRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<MatchingOfferProfileRow> findAllOfferProfileByMemberIdIn(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }

        QRoomProfile latestRoomProfile = new QRoomProfile("latestRoomProfile");
        QOfferRoomType latestOfferRoomType = new QOfferRoomType("latestOfferRoomType");

        List<Tuple> rows = jpaQueryFactory
                .select(roomOfferProfile.memberId, roomOfferProfile.deposit, roomOfferProfile.monthlyRent,
                        roomOfferProfile.regionId, roomType.name)
                .from(roomOfferProfile)
                .join(offerRoomType)
                .on(
                        offerRoomType.roomOfferProfile.id.eq(roomOfferProfile.id),
                        offerRoomType.id.eq(
                                JPAExpressions
                                        .select(latestOfferRoomType.id.max())
                                        .from(latestOfferRoomType)
                                        .where(latestOfferRoomType.roomOfferProfile.id.eq(roomOfferProfile.id))
                        )
                )
                .join(offerRoomType.roomType, roomType)
                .where(
                        roomOfferProfile.memberId.in(memberIds),
                        roomOfferProfile.id.eq(
                                JPAExpressions
                                        .select(latestRoomProfile.id.max())
                                        .from(latestRoomProfile)
                                        .where(latestRoomProfile.memberId.eq(roomOfferProfile.memberId))
                        )
                )
                .fetch();
        List<Long> regionIds = rows.stream().map(row -> row.get(roomOfferProfile.regionId))
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, RegionHierarchyQueryEvent.Info> regions = regionIds.isEmpty() ? Map.of()
                : new RegionHierarchyQueryEvent(regionIds).publish(eventPublisher);
        return rows.stream().filter(row -> row.get(roomOfferProfile.regionId) != null
                        && regions.containsKey(row.get(roomOfferProfile.regionId)))
                .map(row -> {
                    RegionHierarchyQueryEvent.Info region = regions.get(row.get(roomOfferProfile.regionId));
                    return new MatchingOfferProfileRow(row.get(roomOfferProfile.memberId),
                            row.get(roomOfferProfile.deposit), row.get(roomOfferProfile.monthlyRent),
                            region.name(), region.parentName(), region.grandParentName(), row.get(roomType.name));
                }).toList();
    }
}
