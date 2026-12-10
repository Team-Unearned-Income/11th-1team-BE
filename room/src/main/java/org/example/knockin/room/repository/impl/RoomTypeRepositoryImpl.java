package org.example.knockin.room.repository.impl;

import static org.example.knockin.room.entity.QRoomType.roomType;
import static org.example.knockin.room.entity.QRoomTypeFile.roomTypeFile;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.room.dto.MetaRoomTypesDto;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.room.repository.RoomTypeRepositoryCustom;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoomTypeRepositoryImpl implements RoomTypeRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<RoomType> findByRoomTypes(List<Long> roomTypes) {
        return jpaQueryFactory.selectFrom(roomType).where(roomType.id.in(roomTypes)).fetch();
    }

    @Override
    public List<org.example.knockin.room.repository.row.RoomMetadataRow> findMetadataRowsByIsDeleted(Boolean isDeleted) {
        List<Tuple> rows = jpaQueryFactory.select(roomType.id, roomType.name, roomTypeFile.fileId, roomType.isDeleted)
                .from(roomType)
                .leftJoin(roomTypeFile).on(roomTypeFile.roomType.eq(roomType))
                .where(roomType.isDeleted.eq(isDeleted)).fetch();
        return rows.stream().map(row -> new org.example.knockin.room.repository.row.RoomMetadataRow(
                row.get(roomType.id), row.get(roomType.name), row.get(roomTypeFile.fileId), row.get(roomType.isDeleted))).toList();
    }
}
