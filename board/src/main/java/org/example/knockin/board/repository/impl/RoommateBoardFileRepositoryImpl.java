package org.example.knockin.board.repository.impl;

import static org.example.knockin.board.entity.QRoommateBoardFile.roommateBoardFile;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoardDetailDto.Response.FileDetailDto;
import org.example.knockin.board.repository.RoommateBoardFileRepositoryCustom;
import org.example.knockin.board.repository.row.BoardThumbnailRow;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoommateBoardFileRepositoryImpl implements RoommateBoardFileRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<FileDetailDto> getFileDetailDtoByBoardId(Long boardId) {
        List<Tuple> rows = jpaQueryFactory.select(roommateBoardFile.id, roommateBoardFile.fileId)
                .from(roommateBoardFile)
                .where(roommateBoardFile.roommateBoard.id.eq(boardId))
                .orderBy(roommateBoardFile.isThumbnail.desc(), roommateBoardFile.id.asc()).fetch();
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows);
        return rows.stream().filter(row -> isActive(files, row.get(roommateBoardFile.fileId)))
                .limit(10)
                .map(row -> new FileDetailDto(row.get(roommateBoardFile.id),
                        files.get(row.get(roommateBoardFile.fileId)).savedFileName())).toList();
    }

    @Override
    public List<BoardThumbnailRow> findThumbnailsByBoardIds(List<Long> boardIds) {
        List<Tuple> rows = jpaQueryFactory.select(roommateBoardFile.roommateBoard.id, roommateBoardFile.fileId)
                .from(roommateBoardFile)
                .where(roommateBoardFile.roommateBoard.id.in(boardIds), roommateBoardFile.isThumbnail.isTrue()).fetch();
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows);
        return rows.stream().filter(row -> isActive(files, row.get(roommateBoardFile.fileId)))
                .map(row -> new BoardThumbnailRow(row.get(roommateBoardFile.roommateBoard.id),
                        files.get(row.get(roommateBoardFile.fileId)).savedFileName())).toList();
    }

    private Map<Long, FileDetailsQueryEvent.Info> findFiles(List<Tuple> rows) {
        List<Long> ids = rows.stream().map(row -> row.get(roommateBoardFile.fileId))
                .filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : new FileDetailsQueryEvent(ids).publish(eventPublisher);
    }

    private boolean isActive(Map<Long, FileDetailsQueryEvent.Info> files, Long id) {
        FileDetailsQueryEvent.Info file = id == null ? null : files.get(id);
        return file != null && Boolean.FALSE.equals(file.deleted());
    }
}
