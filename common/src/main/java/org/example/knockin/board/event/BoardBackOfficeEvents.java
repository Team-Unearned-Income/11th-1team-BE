package org.example.knockin.board.event;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoBoardDeleteDto;
import org.example.knockin.board.dto.BoBoardDetailDto;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.springframework.data.domain.Pageable;

public final class BoardBackOfficeEvents {
    private BoardBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class FindBoardList extends SynchronousQueryEvent<BoBoardListDto.Response> {
        private final Pageable pageable;
        private final BoBoardListDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindBoard extends SynchronousQueryEvent<Optional<BoBoardDetailDto.Response>> {
        private final Long id;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteBoard extends SynchronousQueryEvent<BoBoardDeleteDto.Response> {
        private final Long id;
        private final BoBoardDeleteDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class RecoverDeleteBoard extends SynchronousQueryEvent<BoBoardDeleteDto.Response> {
        private final Long id;
    }
}
