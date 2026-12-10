package org.example.knockin.room.repository;

import org.example.knockin.room.dto.MetaRoomAddOptionsDto;

import java.util.List;

public interface RoomExtraOptionRepositoryCustom {
    List<org.example.knockin.room.repository.row.RoomMetadataRow> findMetadataRowsByIsDeleted(Boolean isDeleted);
}
