package org.example.knockin.board.repository;

import java.util.List;
import org.example.knockin.board.entity.RoommateBoardOption;

public interface RoommateBoardOptionRepositoryCustom {
    List<RoommateBoardOption> findByBoardId(Long boardId);
}
