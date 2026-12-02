package org.example.knockin.room.repository.impl;

import static org.example.knockin.room.entity.QRoomType.roomType;
import static org.example.knockin.room.entity.QRoomTypeFile.roomTypeFile;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.room.dto.MetaRoomTypesDto;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.room.repository.RoomTypeRepositoryCustom;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoomTypeRepositoryImpl implements RoomTypeRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<RoomType> findByRoomTypes(List<Long> roomTypes) {
        return jpaQueryFactory.selectFrom(roomType).where(roomType.id.in(roomTypes)).fetch();
    }

    @Override
    public List<MetaRoomTypesDto.Response.RoomTypeItem> findAllByIsDeleted(Boolean isDeleted) {
        List<Tuple> rows = jpaQueryFactory.select(roomType.id, roomType.name, roomTypeFile.fileId)
                .from(roomType)
                .leftJoin(roomTypeFile).on(roomTypeFile.roomType.eq(roomType))
                .where(roomType.isDeleted.eq(isDeleted)).fetch();
        List<Long> fileIds = rows.stream().map(row -> row.get(roomTypeFile.fileId))
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, FileDetailsQueryEvent.Info> files = fileIds.isEmpty() ? Map.of()
                : new FileDetailsQueryEvent(fileIds).publish(eventPublisher);
        return rows.stream().map(row -> {
            FileDetailsQueryEvent.Info file = row.get(roomTypeFile.fileId) == null ? null : files.get(row.get(roomTypeFile.fileId));
            return new MetaRoomTypesDto.Response.RoomTypeItem(row.get(roomType.id), row.get(roomType.name),
                    file == null ? null : file.savedFileName());
        }).toList();
    }
}
