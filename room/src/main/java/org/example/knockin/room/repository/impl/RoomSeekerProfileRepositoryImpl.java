package org.example.knockin.room.repository.impl;

import static org.example.knockin.room.entity.QRoomSeekerProfile.roomSeekerProfile;
import static org.example.knockin.room.entity.QRoomSeekerProfileRegion.roomSeekerProfileRegion;
import static org.example.knockin.room.entity.QRoomType.roomType;
import static org.example.knockin.room.entity.QSeekerRoomType.seekerRoomType;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.room.entity.QRoomProfile;
import org.example.knockin.room.repository.RoomSeekerProfileRepositoryCustom;
import org.example.knockin.room.repository.row.MatchingSeekerProfileRow;
import org.example.knockin.room.repository.row.MatchingSeekerRegionRow;
import org.example.knockin.room.repository.row.MatchingSeekerRoomTypeRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoomSeekerProfileRepositoryImpl implements RoomSeekerProfileRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<MatchingSeekerProfileRow> findAllSeekerProfileByMemberIdIn(List<Long> memberIds) {

        QRoomProfile latestRoomProfile = new QRoomProfile("latestRoomProfile");

        return jpaQueryFactory
                .select(Projections.constructor(
                        MatchingSeekerProfileRow.class,
                        roomSeekerProfile.memberId,
                        roomSeekerProfile.minDeposit,
                        roomSeekerProfile.maxDeposit,
                        roomSeekerProfile.minMonthlyRent,
                        roomSeekerProfile.maxMonthlyRent
                ))
                .from(roomSeekerProfile)
                .where(
                        roomSeekerProfile.memberId.in(memberIds),
                        roomSeekerProfile.id.eq(
                                JPAExpressions
                                        .select(latestRoomProfile.id.max())
                                        .from(latestRoomProfile)
                                        .where(latestRoomProfile.memberId.eq(roomSeekerProfile.memberId))
                        )
                )
                .fetch();
    }

    @Override
    public List<MatchingSeekerRegionRow> findAllSeekerRegionByMemberIdIn(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }

        QRoomProfile latestRoomProfile = new QRoomProfile("latestRoomProfile");
        List<Tuple> rows = jpaQueryFactory
                .select(roomSeekerProfile.memberId, roomSeekerProfileRegion.regionId)
                .from(roomSeekerProfileRegion)
                .join(roomSeekerProfileRegion.roomSeekerProfile, roomSeekerProfile)
                .where(
                        roomSeekerProfile.memberId.in(memberIds),
                        roomSeekerProfile.id.eq(
                                JPAExpressions
                                        .select(latestRoomProfile.id.max())
                                        .from(latestRoomProfile)
                                        .where(latestRoomProfile.memberId.eq(roomSeekerProfile.memberId))
                        )
                )
                .fetch();
        List<Long> regionIds = rows.stream().map(row -> row.get(roomSeekerProfileRegion.regionId))
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, RegionHierarchyQueryEvent.Info> regions = regionIds.isEmpty() ? Map.of()
                : new RegionHierarchyQueryEvent(regionIds).publish(eventPublisher);
        return rows.stream().filter(row -> row.get(roomSeekerProfileRegion.regionId) != null
                        && regions.containsKey(row.get(roomSeekerProfileRegion.regionId)))
                .map(row -> {
                    RegionHierarchyQueryEvent.Info region = regions.get(row.get(roomSeekerProfileRegion.regionId));
                    return new MatchingSeekerRegionRow(row.get(roomSeekerProfile.memberId),
                            region.name(), region.parentName(), region.grandParentName());
                }).toList();
    }

    @Override
    public List<MatchingSeekerRoomTypeRow> findAllSeekerRoomTypeByMemberIdIn(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return List.of();
        }

        QRoomProfile latestRoomProfile = new QRoomProfile("latestRoomProfile");

        return jpaQueryFactory
                .select(Projections.constructor(
                        MatchingSeekerRoomTypeRow.class,
                        roomSeekerProfile.memberId,
                        roomType.name
                ))
                .from(seekerRoomType)
                .join(seekerRoomType.roomSeekerProfile, roomSeekerProfile)
                .join(seekerRoomType.roomType, roomType)
                .where(
                        roomSeekerProfile.memberId.in(memberIds),
                        roomSeekerProfile.id.eq(
                                JPAExpressions
                                        .select(latestRoomProfile.id.max())
                                        .from(latestRoomProfile)
                                        .where(latestRoomProfile.memberId.eq(roomSeekerProfile.memberId))
                        )
                )
                .fetch();
    }
}
