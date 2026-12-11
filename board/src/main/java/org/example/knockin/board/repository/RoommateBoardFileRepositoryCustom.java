package org.example.knockin.board.repository;

import java.util.List;
import org.example.knockin.board.repository.row.BoardFileRow;

public interface RoommateBoardFileRepositoryCustom {
    List<BoardFileRow> findFileRowsByBoardId(Long boardId);

    List<BoardFileRow> findThumbnailRowsByBoardIds(List<Long> boardIds);
}
