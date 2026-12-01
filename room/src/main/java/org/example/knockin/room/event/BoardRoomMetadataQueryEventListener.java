package org.example.knockin.room.event;

import static org.example.knockin.room.entity.QRoomExtraOption.roomExtraOption;
import static org.example.knockin.room.entity.QRoomType.roomType;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.room.entity.QRoomExtraOptionFile;
import org.example.knockin.room.entity.QRoomTypeFile;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardRoomMetadataQueryEventListener {
    private final JPAQueryFactory queryFactory;
    private final ApplicationEventPublisher eventPublisher;

    @EventListener
    public void handle(RoomTypeCatalogQueryEvent event) {
        QRoomTypeFile selected = new QRoomTypeFile("boardSelectedRoomTypeFile");
        QRoomTypeFile latest = new QRoomTypeFile("boardLatestRoomTypeFile");
        List<Tuple> rows = queryFactory.select(roomType.id, roomType.name, selected.fileId)
                .from(roomType)
                .leftJoin(selected).on(selected.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.roomType.eq(roomType)))).fetch();
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows.stream().map(row -> row.get(selected.fileId)).toList());
        event.complete(rows.stream().map(row -> new RoomTypeCatalogQueryEvent.Info(
                        row.get(roomType.id), row.get(roomType.name), activeFileName(files, row.get(selected.fileId))))
                .collect(Collectors.toUnmodifiableMap(RoomTypeCatalogQueryEvent.Info::id, row -> row)));
    }

    @EventListener
    public void handle(RoomExtraOptionsQueryEvent event) {
        if (event.getOptionIds().isEmpty()) {
            event.complete(List.of());
            return;
        }
        QRoomExtraOptionFile selected = new QRoomExtraOptionFile("boardSelectedOptionFile");
        QRoomExtraOptionFile latest = new QRoomExtraOptionFile("boardLatestOptionFile");
        List<Tuple> rows = queryFactory.select(roomExtraOption.id, roomExtraOption.name,
                        selected.fileId, roomExtraOption.isDeleted)
                .from(roomExtraOption)
                .leftJoin(selected).on(selected.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                        .where(latest.roomExtraOption.eq(roomExtraOption))))
                .where(roomExtraOption.id.in(event.getOptionIds())).fetch();
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows.stream().map(row -> row.get(selected.fileId)).toList());
        event.complete(rows.stream().map(row -> new RoomExtraOptionsQueryEvent.Info(
                row.get(roomExtraOption.id), row.get(roomExtraOption.name),
                activeFileName(files, row.get(selected.fileId)), row.get(roomExtraOption.isDeleted))).toList());
    }

    private Map<Long, FileDetailsQueryEvent.Info> findFiles(List<Long> fileIds) {
        List<Long> ids = fileIds.stream().filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : new FileDetailsQueryEvent(ids).publish(eventPublisher);
    }

    private String activeFileName(Map<Long, FileDetailsQueryEvent.Info> files, Long fileId) {
        FileDetailsQueryEvent.Info file = fileId == null ? null : files.get(fileId);
        return file != null && Boolean.FALSE.equals(file.deleted()) ? file.savedFileName() : null;
    }

}
