package org.example.knockin.room.event;

import static org.example.knockin.room.entity.QRoomExtraOption.roomExtraOption;
import static org.example.knockin.room.entity.QRoomType.roomType;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.entity.QFile;
import org.example.knockin.room.entity.QRoomExtraOptionFile;
import org.example.knockin.room.entity.QRoomTypeFile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardRoomMetadataQueryEventListener {
    private final JPAQueryFactory queryFactory;

    @EventListener
    public void handle(RoomTypeCatalogQueryEvent event) {
        QRoomTypeFile selected = new QRoomTypeFile("boardSelectedRoomTypeFile");
        QRoomTypeFile latest = new QRoomTypeFile("boardLatestRoomTypeFile");
        QFile file = new QFile("boardRoomTypeImage");
        List<RoomTypeCatalogQueryEvent.Info> rows = queryFactory.select(Projections.constructor(RoomTypeCatalogQueryEvent.Info.class,
                        roomType.id, roomType.name, file.savedFileName))
                .from(roomType)
                .leftJoin(selected).on(selected.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.roomType.eq(roomType))))
                .leftJoin(file).on(selected.fileId.eq(file.id), file.isDeleted.isFalse()).fetch();
        event.complete(rows.stream().collect(Collectors.toUnmodifiableMap(RoomTypeCatalogQueryEvent.Info::id, row -> row)));
    }

    @EventListener
    public void handle(RoomExtraOptionsQueryEvent event) {
        if (event.getOptionIds().isEmpty()) {
            event.complete(List.of());
            return;
        }
        QRoomExtraOptionFile selected = new QRoomExtraOptionFile("boardSelectedOptionFile");
        QRoomExtraOptionFile latest = new QRoomExtraOptionFile("boardLatestOptionFile");
        QFile file = new QFile("boardOptionImage");
        event.complete(queryFactory.select(Projections.constructor(RoomExtraOptionsQueryEvent.Info.class,
                        roomExtraOption.id, roomExtraOption.name, file.savedFileName, roomExtraOption.isDeleted))
                .from(roomExtraOption)
                .leftJoin(selected).on(selected.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.roomExtraOption.eq(roomExtraOption))))
                .leftJoin(file).on(selected.fileId.eq(file.id), file.isDeleted.isFalse())
                .where(roomExtraOption.id.in(event.getOptionIds())).fetch());
    }
}
