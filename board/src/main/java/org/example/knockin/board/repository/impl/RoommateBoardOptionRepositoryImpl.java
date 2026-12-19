package org.example.knockin.board.repository.impl;

import static org.example.knockin.board.entity.QRoommateBoardOption.roommateBoardOption;

import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.entity.RoommateBoardOption;
import org.example.knockin.board.repository.RoommateBoardOptionRepositoryCustom;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoommateBoardOptionRepositoryImpl implements RoommateBoardOptionRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<RoommateBoardOption> findByBoardId(Long boardId) {
        return jpaQueryFactory.selectFrom(roommateBoardOption)
                .where(roommateBoardOption.roommateBoard.id.eq(boardId)).fetch();
    }
}
