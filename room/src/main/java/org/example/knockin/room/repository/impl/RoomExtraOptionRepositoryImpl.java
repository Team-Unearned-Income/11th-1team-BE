package org.example.knockin.room.repository.impl;

import static org.example.knockin.room.entity.QRoomExtraOption.roomExtraOption;
import static org.example.knockin.room.entity.QRoomExtraOptionFile.roomExtraOptionFile;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.room.dto.MetaRoomAddOptionsDto;
import org.example.knockin.room.repository.RoomExtraOptionRepositoryCustom;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoomExtraOptionRepositoryImpl implements RoomExtraOptionRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<MetaRoomAddOptionsDto.Response.RoomAddOptionItem> findAllByIsDeleted(Boolean isDeleted) {
        List<Tuple> rows = jpaQueryFactory.select(roomExtraOption.id, roomExtraOption.name, roomExtraOptionFile.fileId)
                .from(roomExtraOption)
                .leftJoin(roomExtraOptionFile).on(roomExtraOptionFile.roomExtraOption.eq(roomExtraOption))
                .where(roomExtraOption.isDeleted.eq(isDeleted)).fetch();
        List<Long> fileIds = rows.stream().map(row -> row.get(roomExtraOptionFile.fileId))
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, FileDetailsQueryEvent.Info> files = fileIds.isEmpty() ? Map.of()
                : new FileDetailsQueryEvent(fileIds).publish(eventPublisher);
        return rows.stream().map(row -> {
            FileDetailsQueryEvent.Info file = row.get(roomExtraOptionFile.fileId) == null ? null : files.get(row.get(roomExtraOptionFile.fileId));
            return new MetaRoomAddOptionsDto.Response.RoomAddOptionItem(row.get(roomExtraOption.id), row.get(roomExtraOption.name),
                    file == null ? null : file.savedFileName());
        }).toList();
    }
}
