package org.example.knockin.board.repository.impl;

import static org.example.knockin.board.entity.QRoommateBoardFile.roommateBoardFile;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.repository.RoommateBoardFileRepositoryCustom;
import org.example.knockin.board.repository.row.BoardFileRow;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoommateBoardFileRepositoryImpl implements RoommateBoardFileRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<BoardFileRow> findFileRowsByBoardId(Long boardId) {
        return jpaQueryFactory.select(Projections.constructor(BoardFileRow.class,
                        roommateBoardFile.id, roommateBoardFile.roommateBoard.id, roommateBoardFile.fileId))
                .from(roommateBoardFile)
                .where(roommateBoardFile.roommateBoard.id.eq(boardId))
                .orderBy(roommateBoardFile.isThumbnail.desc(), roommateBoardFile.id.asc())
                .fetch();
    }

    @Override
    public List<BoardFileRow> findThumbnailRowsByBoardIds(List<Long> boardIds) {
        if (boardIds.isEmpty()) return List.of();
        return jpaQueryFactory.select(Projections.constructor(BoardFileRow.class,
                        roommateBoardFile.id, roommateBoardFile.roommateBoard.id, roommateBoardFile.fileId))
                .from(roommateBoardFile)
                .where(roommateBoardFile.roommateBoard.id.in(boardIds), roommateBoardFile.isThumbnail.isTrue())
                .fetch();
    }
}
