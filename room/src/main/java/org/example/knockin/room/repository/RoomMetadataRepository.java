package org.example.knockin.room.repository;

import static org.example.knockin.room.entity.QRoomExtraOption.roomExtraOption;
import static org.example.knockin.room.entity.QRoomType.roomType;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.room.entity.QRoomExtraOptionFile;
import org.example.knockin.room.entity.QRoomTypeFile;
import org.example.knockin.room.repository.row.RoomMetadataRow;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoomMetadataRepository {
    private final JPAQueryFactory queryFactory;

    public List<RoomMetadataRow> findTypeCatalog() {
        QRoomTypeFile selected = new QRoomTypeFile("boardSelectedRoomTypeFile");
        QRoomTypeFile latest = new QRoomTypeFile("boardLatestRoomTypeFile");
        return queryFactory.select(Projections.constructor(RoomMetadataRow.class,
                        roomType.id, roomType.name, selected.fileId, roomType.isDeleted))
                .from(roomType)
                .leftJoin(selected).on(selected.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.roomType.eq(roomType)))).fetch();
    }

    public List<RoomMetadataRow> findOptions(List<Long> optionIds) {
        if (optionIds.isEmpty()) return List.of();
        QRoomExtraOptionFile selected = new QRoomExtraOptionFile("boardSelectedOptionFile");
        QRoomExtraOptionFile latest = new QRoomExtraOptionFile("boardLatestOptionFile");
        return queryFactory.select(Projections.constructor(RoomMetadataRow.class,
                        roomExtraOption.id, roomExtraOption.name, selected.fileId, roomExtraOption.isDeleted))
                .from(roomExtraOption)
                .leftJoin(selected).on(selected.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.roomExtraOption.eq(roomExtraOption))))
                .where(roomExtraOption.id.in(optionIds)).fetch();
    }
}
