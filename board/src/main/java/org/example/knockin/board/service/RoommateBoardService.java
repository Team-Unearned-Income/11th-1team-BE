package org.example.knockin.board.service;

import java.io.IOException;
import java.util.List;

import org.example.knockin.board.dto.*;
import org.example.knockin.declaration.dto.MemberReportDto;
import org.example.knockin.declaration.dto.ReportDto;
import org.example.knockin.util.dto.MatchDetailDto;
import org.example.knockin.util.dto.MatchDto;
import org.example.knockin.util.dto.MatchListDto;
import org.example.knockin.board.dto.BoardListDto.Response;
import org.example.knockin.board.entity.RoommateBoard;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

public interface RoommateBoardService {
    Slice<MatchListDto.Response> findMatchingList(@Nullable Long memberId, MatchListDto.Request request);
    MatchDetailDto.Response findMatchingDetail(Long targetMemberId, @Nullable Long requesterId);
    MatchDto.Response likeMatching(Long senderId, Long receiverId);
    MemberReportDto.Response reportMatching(Long reporterId, Long reportedId, MemberReportDto.Request request);

    Long findExistingBoardId(Long boardId);
    List<Long> findBoardIdsByMemberIds(List<Long> memberIds);
    void deleteForMembers(List<Long> memberIds);
    BoardDto.Response save(BoardDto.Request request, Long memberId, @Nullable List<MultipartFile> files);
    BoardPreSignedDto.Response saveBoardPreSigned(BoardPreSignedDto.Request request, Long memberId);
    Slice<Response> getBoardList(BoardListDto.Request request, Pageable pageable, @Nullable Long requesterId);
    BoardDetailDto.Response getBoardDetail(Long boardId, Long memberId);
    Page<MyBoardListDto.Response.BoardItem> getMyBoardList(Pageable page, Long memberId);
    BoardEditDto.Response getEditForm(Long memberId, Long boardId);

    @Transactional(rollbackFor = IOException.class)
    BoardModifyDto.Response modify(Long memberId, Long boardId, BoardModifyDto.Request request, @Nullable List<MultipartFile> files);

    BoardPreSignedModifyDto.Response modifyBoardPreSigned(Long memberId, Long boardId, BoardPreSignedModifyDto.Request request);

    BoardDto.Response likeBoard(Long boardId, Long memberId);

    BoardDto.Response deleteBoard(Long boardId, Long memberId);

    ReportDto.Response reportBoard(ReportDto.Request request, Long boardId, Long memberId);

    List<BoBoardListDto.Response.BoardInfo> findBackOfficeBoardList(Pageable pageable, BoBoardListDto.Request request);

    BoBoardDetailDto.Response findBackOffcieBoard(Long id);

    RoommateBoard deleteBackOfficeBoard(Long id, String rejectReason);
    RoommateBoard recoverDeleteBoard(Long id);
}
