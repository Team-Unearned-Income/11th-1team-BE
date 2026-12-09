package org.example.knockin.board.event;

import lombok.RequiredArgsConstructor;
import java.util.List;
import org.example.knockin.board.dto.MyBoardListDto;
import org.springframework.data.domain.Pageable;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
@RequiredArgsConstructor
public class MemberBoardListQueryEvent extends SynchronousQueryEvent<List<MyBoardListDto.Response.BoardItem>> {
    private final Pageable pageable;
    private final Long memberId;
}
