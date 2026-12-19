package org.example.knockin.board.repository.row;

public record BoardFileRow(
        Long boardFileId,
        Long boardId,
        Long fileId
) {
}
