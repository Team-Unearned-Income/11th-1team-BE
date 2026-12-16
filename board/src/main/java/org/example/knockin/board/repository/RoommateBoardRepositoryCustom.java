package org.example.knockin.board.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.repository.row.BoardListSourceRow;
import org.example.knockin.board.repository.row.BoardDetailSourceRow;
import org.example.knockin.board.repository.row.BoardEditSourceRow;
import org.example.knockin.board.repository.row.BackOfficeBoardListRow;
import org.example.knockin.board.repository.row.BackOfficeBoardDetailRow;
import org.example.knockin.board.repository.row.BoardSearchScope;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.board.dto.BoardListDto;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface RoommateBoardRepositoryCustom {
    List<Long> findIdsByMemberIds(List<Long> memberIds);
    void deleteForMembers(List<Long> memberIds);
    Slice<BoardListSourceRow> search(BoardListDto.Request request, Pageable pageable, LocalDateTime endDate, @Nullable Long requesterId, BoardSearchScope scope);
    Optional<BoardDetailSourceRow> getBasicInfo(Long boardId);
    Page<BoardListSourceRow> findMyBoardList(Pageable page, Long memberId, List<Long> roomTypeIds, List<Long> regionIds);
    Optional<BoardEditSourceRow> getEditRow(Long boardId);
    List<BackOfficeBoardListRow> findBackOfficeBoardList(Pageable pageable, BoBoardListDto.Request request, List<Long> keywordRegionIds, List<Long> keywordMemberIds);
    Optional<BackOfficeBoardDetailRow> findBackOffcieBoard(Long id);
    int increaseHitsById(Long boardId);
    Optional<RoommateBoard> findByIdForUpdate(Long boardId);
}
