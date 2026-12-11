package org.example.knockin.board.service.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoardDetailDto.Response.FileDetailDto;
import org.example.knockin.board.dto.BoardPreSignedDto;
import org.example.knockin.board.dto.BoardPreSignedModifyDto;
import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.entity.RoommateBoardFile;
import org.example.knockin.board.repository.RoommateBoardFileRepository;
import org.example.knockin.board.repository.row.BoardFileRow;
import org.example.knockin.board.repository.row.BoardThumbnailRow;
import org.example.knockin.meta.event.BoardImageSaveEvent;
import org.example.knockin.meta.event.BoardPresignedImageSaveEvent;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.meta.event.FileNamesQueryEvent;
import org.example.knockin.meta.event.FileSoftDeleteEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class RoommateBoardFileServiceImpl {

    private final RoommateBoardFileRepository roommateBoardFileRepository;
    private final ApplicationEventPublisher eventPublisher;

    public List<RoommateBoardFile> saveAll(RoommateBoard roommateBoard, List<MultipartFile> multipartFiles, List<Boolean> thumbnails) throws IOException {
        List<RoommateBoardFile> roommateBoardFiles = new ArrayList<>();
        for (int i = 0; i < multipartFiles.size(); i++) {
            Long fileId = saveFile(multipartFiles.get(i));
            roommateBoardFiles.add(saveRoommateBoardFile(roommateBoard, fileId, thumbnails.get(i)));
        }
        return roommateBoardFiles;
    }

    public RoommateBoardFile save(RoommateBoard roommateBoard, MultipartFile multipartFile, Boolean thumbnail) throws IOException {
        Long fileId = saveFile(multipartFile);
        return saveRoommateBoardFile(roommateBoard, fileId, thumbnail);
    }

    private Long saveFile(MultipartFile multipartFile) throws IOException {
        return new BoardImageSaveEvent(multipartFile).publish(eventPublisher);
    }

    private RoommateBoardFile saveRoommateBoardFile(RoommateBoard roommateBoard, Long fileId, Boolean thumbnail) {
        RoommateBoardFile roommateBoardFile = RoommateBoardFile.builder()
                .roommateBoard(roommateBoard)
                .fileId(fileId)
                .isThumbnail(thumbnail)
                .build();

        return roommateBoardFileRepository.save(roommateBoardFile);
    }

    public void saveAllPreSigned(RoommateBoard board, List<BoardPreSignedDto.Request.FileDto> images, Long memberId) {
        for (BoardPreSignedDto.Request.FileDto image : images) {
            Long fileId = new BoardPresignedImageSaveEvent(image.getFileKey(), image.getOriginalFilename(), memberId).publish(eventPublisher);
            saveRoommateBoardFile(board, fileId, image.isThumbnail());
        }
    }

    public void saveAllModifyPreSigned(RoommateBoard board, List<BoardPreSignedModifyDto.Request.FileDto> images, Long memberId) {
        for (BoardPreSignedModifyDto.Request.FileDto image : images) {
            Long fileId = new BoardPresignedImageSaveEvent(image.getFileKey(), image.getOriginalFilename(), memberId).publish(eventPublisher);
            saveRoommateBoardFile(board, fileId, image.isThumbnail());
        }
    }

    public List<FileDetailDto> findFileDetailDtoByBoardId(Long boardId) {
        List<BoardFileRow> rows = roommateBoardFileRepository.findFileRowsByBoardId(boardId);
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows);
        return rows.stream()
                .filter(row -> isActive(files, row.fileId()))
                .limit(10)
                .map(row -> new FileDetailDto(row.boardFileId(), files.get(row.fileId()).savedFileName()))
                .toList();
    }

    public List<BoardThumbnailRow> findThumbnailsByBoardIds(List<Long> boardIds) {
        List<BoardFileRow> rows = roommateBoardFileRepository.findThumbnailRowsByBoardIds(boardIds);
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows);
        return rows.stream()
                .filter(row -> isActive(files, row.fileId()))
                .map(row -> new BoardThumbnailRow(row.boardId(), files.get(row.fileId()).savedFileName()))
                .toList();
    }

    private Map<Long, FileDetailsQueryEvent.Info> findFiles(List<BoardFileRow> rows) {
        List<Long> ids = rows.stream().map(BoardFileRow::fileId)
                .filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : new FileDetailsQueryEvent(ids).publish(eventPublisher);
    }

    private boolean isActive(Map<Long, FileDetailsQueryEvent.Info> files, Long id) {
        FileDetailsQueryEvent.Info file = id == null ? null : files.get(id);
        return file != null && Boolean.FALSE.equals(file.deleted());
    }

    public List<RoommateBoardFile> findAllByRoommateBoard(RoommateBoard roommateBoard) {
        return roommateBoardFileRepository.findByRoommateBoard(roommateBoard);
    }

    public List<String> findSavedFileNames(List<RoommateBoardFile> boardFiles) {
        if (boardFiles.isEmpty()) return List.of();
        return new ArrayList<>(new FileNamesQueryEvent(boardFiles.stream().map(RoommateBoardFile::getFileId).toList())
                .publish(eventPublisher).values());
    }

    public void softDelete(RoommateBoardFile roommateBoardFile) {
        new FileSoftDeleteEvent(roommateBoardFile.getFileId()).publish(eventPublisher);
        roommateBoardFileRepository.delete(roommateBoardFile);
    }

}
