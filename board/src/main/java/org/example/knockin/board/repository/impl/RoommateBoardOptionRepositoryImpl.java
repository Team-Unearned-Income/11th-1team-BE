package org.example.knockin.board.repository.impl;

import static org.example.knockin.board.entity.QRoommateBoardOption.roommateBoardOption;

import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoardDetailDto.Response.RoomExtraOptionInfo;
import org.example.knockin.board.entity.RoommateBoardOption;
import org.example.knockin.board.repository.RoommateBoardOptionRepositoryCustom;
import org.example.knockin.room.event.RoomExtraOptionsQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoommateBoardOptionRepositoryImpl implements RoommateBoardOptionRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<RoomExtraOptionInfo> getExtraOptionsByBoardId(Long boardId) {
        List<RoommateBoardOption> links = jpaQueryFactory.selectFrom(roommateBoardOption)
                .where(roommateBoardOption.roommateBoard.id.eq(boardId)).fetch();
        if (links.isEmpty()) return List.of();
        Map<Long, RoomExtraOptionsQueryEvent.Info> options = activeOptions(links);
        return links.stream().filter(link -> options.containsKey(link.getRoomExtraOptionId()))
                .map(link -> {
                    RoomExtraOptionsQueryEvent.Info option = options.get(link.getRoomExtraOptionId());
                    return new RoomExtraOptionInfo(option.id(), option.name(), option.imageUrl());
                }).toList();
    }

    @Override
    public List<RoommateBoardOption> findWithRoomExtraOptionByBoardId(Long boardId) {
        List<RoommateBoardOption> links = jpaQueryFactory.selectFrom(roommateBoardOption)
                .where(roommateBoardOption.roommateBoard.id.eq(boardId)).fetch();
        if (links.isEmpty()) return List.of();
        Map<Long, RoomExtraOptionsQueryEvent.Info> options = activeOptions(links);
        return links.stream().filter(link -> options.containsKey(link.getRoomExtraOptionId())).toList();
    }

    private Map<Long, RoomExtraOptionsQueryEvent.Info> activeOptions(List<RoommateBoardOption> links) {
        return new RoomExtraOptionsQueryEvent(links.stream().map(RoommateBoardOption::getRoomExtraOptionId).distinct().toList())
                .publish(eventPublisher).stream().filter(option -> !option.deleted())
                .collect(Collectors.toMap(RoomExtraOptionsQueryEvent.Info::id, option -> option));
    }
}
