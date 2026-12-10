package org.example.knockin.board.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoardDetailDto.Response.RoomExtraOptionInfo;
import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.entity.RoommateBoardOption;
import org.example.knockin.board.repository.RoommateBoardOptionRepository;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MetaErrorCode;
import org.example.knockin.room.event.RoomExtraOptionIdsQueryEvent;
import org.example.knockin.room.event.RoomExtraOptionsQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoommateBoardOptionServiceImpl {
    private final ApplicationEventPublisher eventPublisher;
    private final RoommateBoardOptionRepository roommateBoardOptionRepository;

    public List<RoommateBoardOption> saveByExtraOptionsIds(RoommateBoard roommateBoard, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<Long> uniqueIds = ids.stream().distinct().toList();
        List<Long> roomExtraOptions = new RoomExtraOptionIdsQueryEvent(uniqueIds).publish(eventPublisher);

        if (uniqueIds.size() != roomExtraOptions.size()) {
            throw new BusinessException(MetaErrorCode.EXTRA_OPTION_NOT_FOUND);
        }

        return saveAll(roommateBoard, roomExtraOptions);
    }

    public List<RoommateBoardOption> saveAll(RoommateBoard roommateBoard, List<Long> roomExtraOptions) {
        if (roomExtraOptions.isEmpty()) {
            return List.of();
        }

        List<RoommateBoardOption> roommateBoardOptions = roomExtraOptions.stream()
                .map(roomExtraOption -> RoommateBoardOption.builder()
                        .roommateBoard(roommateBoard)
                        .roomExtraOptionId(roomExtraOption)
                        .build())
                .toList();

        return roommateBoardOptionRepository.saveAll(roommateBoardOptions);
    }

    public List<RoomExtraOptionInfo> findExtraOptionsByBoardId(Long boardId) {
        List<RoommateBoardOption> links = roommateBoardOptionRepository.findByBoardId(boardId);
        if (links.isEmpty()) return List.of();
        Map<Long, RoomExtraOptionsQueryEvent.Info> options = activeOptions(links);
        return links.stream().filter(link -> options.containsKey(link.getRoomExtraOptionId()))
                .map(link -> {
                    RoomExtraOptionsQueryEvent.Info option = options.get(link.getRoomExtraOptionId());
                    return new RoomExtraOptionInfo(option.id(), option.name(), option.imageUrl());
                }).toList();
    }

    public List<RoommateBoardOption> findWithRoomExtraOptionByBoardId(Long boardId) {
        List<RoommateBoardOption> links = roommateBoardOptionRepository.findByBoardId(boardId);
        if (links.isEmpty()) return List.of();
        Map<Long, RoomExtraOptionsQueryEvent.Info> options = activeOptions(links);
        return links.stream().filter(link -> options.containsKey(link.getRoomExtraOptionId())).toList();
    }

    private Map<Long, RoomExtraOptionsQueryEvent.Info> activeOptions(List<RoommateBoardOption> links) {
        return new RoomExtraOptionsQueryEvent(links.stream().map(RoommateBoardOption::getRoomExtraOptionId).distinct().toList())
                .publish(eventPublisher).stream().filter(option -> !option.deleted())
                .collect(Collectors.toMap(RoomExtraOptionsQueryEvent.Info::id, option -> option));
    }

    public void deleteAll(List<RoommateBoardOption> roommateBoardOptions) {
        if (roommateBoardOptions.isEmpty()) {
            return;
        }

        roommateBoardOptionRepository.deleteAll(roommateBoardOptions);
    }

    public void deleteByExtraOptionIds(List<RoommateBoardOption> roommateBoardOptions, List<Long> extraOptionIds) {
        if (extraOptionIds == null || extraOptionIds.isEmpty()) {
            return;
        }

        Map<Long, RoommateBoardOption> extraOptionIdMap = roommateBoardOptions.stream()
                .collect(Collectors.toMap(
                        option -> option.getRoomExtraOptionId(),
                        Function.identity(),
                        (first, second) -> first)
                );

        List<RoommateBoardOption> deleteTargets = extraOptionIds.stream()
                .map(extraOptionIdMap::get)
                .filter(Objects::nonNull)
                .toList();

        deleteAll(deleteTargets);
    }
}
