package org.example.knockin.room.repository;

import java.util.List;
import org.example.knockin.room.dto.MetaRoomAddOptionsDto;
import org.example.knockin.room.repository.row.RoomMetadataRow;

public interface RoomExtraOptionRepositoryCustom {
    List<RoomMetadataRow> findMetadataRowsByIsDeleted(Boolean isDeleted);
}
