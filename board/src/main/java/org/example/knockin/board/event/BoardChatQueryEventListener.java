package org.example.knockin.board.event;

import static org.example.knockin.board.entity.QRoommateBoard.roommateBoard;

import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.repository.RoommateBoardRepository;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.RoommateBoardErrorCode;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardChatQueryEventListener {
    private final RoommateBoardRepository roommateBoardRepository;
    private final JPAQueryFactory queryFactory;

    @EventListener
    public void handle(BoardExistsQueryEvent event) {
        event.complete(roommateBoardRepository.findById(event.getBoardId())
                .orElseThrow(() -> new BusinessException(RoommateBoardErrorCode.ROOMMATE_BOARD_NOT_FOUND)).getId());
    }

    @EventListener
    public void handle(MemberBoardIdsQueryEvent event) {
        event.complete(event.getMemberIds().isEmpty() ? List.of() : queryFactory.select(roommateBoard.id)
                .from(roommateBoard).where(roommateBoard.memberId.in(event.getMemberIds())).fetch());
    }
}
