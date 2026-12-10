package org.example.knockin.board.service.impl;

import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoBoardDeleteDto;
import org.example.knockin.board.dto.BoBoardDetailDto;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.board.service.impl.RoommateBoardServiceImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BoardBackOfficeService {
    private final RoommateBoardServiceImpl roommateBoardService;

    @Transactional(readOnly = true)
    public BoBoardListDto.Response findBoardList(Pageable pageable, BoBoardListDto.Request request) {
        return BoBoardListDto.Response.builder()
                .boardInfoList(roommateBoardService.findBackOfficeBoardList(pageable, request)).build();
    }

    @Transactional(readOnly = true)
    public Optional<BoBoardDetailDto.Response> findBoard(Long id) {
        return Optional.ofNullable(roommateBoardService.findBackOffcieBoard(id));
    }

    @Transactional
    public BoBoardDeleteDto.Response deleteBoard(Long id, BoBoardDeleteDto.Request request) {
        roommateBoardService.deleteBackOfficeBoard(id, request.getRejectReason());
        return BoBoardDeleteDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public BoBoardDeleteDto.Response recoverDeleteBoard(Long id) {
        roommateBoardService.recoverDeleteBoard(id);
        return BoBoardDeleteDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }
}
