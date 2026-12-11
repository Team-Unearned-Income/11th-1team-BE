package org.example.knockin.room.repository;

import java.util.List;
import org.example.knockin.room.dto.MetaRoomTypesDto;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.room.repository.row.RoomMetadataRow;

public interface RoomTypeRepositoryCustom {
    List<RoomType> findByRoomTypes(List<Long> roomTypes);
    List<RoomMetadataRow> findMetadataRowsByIsDeleted(Boolean isDeleted);
}