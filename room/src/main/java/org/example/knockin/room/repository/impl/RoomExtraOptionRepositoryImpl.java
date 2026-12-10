package org.example.knockin.room.repository.impl;

import static org.example.knockin.room.entity.QRoomExtraOption.roomExtraOption;
import static org.example.knockin.room.entity.QRoomExtraOptionFile.roomExtraOptionFile;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.room.dto.MetaRoomAddOptionsDto;
import org.example.knockin.room.repository.RoomExtraOptionRepositoryCustom;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoomExtraOptionRepositoryImpl implements RoomExtraOptionRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<org.example.knockin.room.repository.row.RoomMetadataRow> findMetadataRowsByIsDeleted(Boolean isDeleted) {
        List<Tuple> rows = jpaQueryFactory.select(roomExtraOption.id, roomExtraOption.name, roomExtraOptionFile.fileId, roomExtraOption.isDeleted)
                .from(roomExtraOption)
                .leftJoin(roomExtraOptionFile).on(roomExtraOptionFile.roomExtraOption.eq(roomExtraOption))
                .where(roomExtraOption.isDeleted.eq(isDeleted)).fetch();
        return rows.stream().map(row -> new org.example.knockin.room.repository.row.RoomMetadataRow(
                row.get(roomExtraOption.id), row.get(roomExtraOption.name), row.get(roomExtraOptionFile.fileId), row.get(roomExtraOption.isDeleted))).toList();
    }
}
