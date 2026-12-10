package org.example.knockin.room.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.room.dto.MetaRoomAddOptionsDto;
import org.example.knockin.room.entity.RoomExtraOption;
import org.example.knockin.room.entity.RoomExtraOptionFile;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.RoomTypeErrorCode;
import org.example.knockin.room.repository.RoomExtraOptionFileRepository;
import org.example.knockin.room.repository.RoomExtraOptionRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomExtraOptionServiceImpl {
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;
    private final RoomExtraOptionRepository roomExtraOptionRepository;
    private final RoomExtraOptionFileRepository roomExtraOptionFileRepository;

    public List<RoomExtraOption> findAllById(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return roomExtraOptionRepository.findAllById(ids);
    }

    public List<MetaRoomAddOptionsDto.Response.RoomAddOptionItem> findAllByIsDeleted(boolean isDeleted) {
        var rows = roomExtraOptionRepository.findMetadataRowsByIsDeleted(isDeleted);
        List<Long> ids = rows.stream().map(org.example.knockin.room.repository.row.RoomMetadataRow::fileId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        java.util.Map<Long, org.example.knockin.meta.event.FileDetailsQueryEvent.Info> files = ids.isEmpty() ? java.util.Map.of()
                : new org.example.knockin.meta.event.FileDetailsQueryEvent(ids).publish(eventPublisher);
        return rows.stream().map(row -> {
            var file = row.fileId() == null ? null : files.get(row.fileId());
            return new MetaRoomAddOptionsDto.Response.RoomAddOptionItem(row.id(), row.name(), file == null ? null : file.savedFileName());
        }).toList();
    }

    public MetaRoomAddOptionsDto.Response findAllActiveRoomExtraOptions() {
        return MetaRoomAddOptionsDto.Response.builder()
                .roomAddOption(findAllByIsDeleted(false)).build();
    }

    public List<RoomExtraOption> findRoomExtraOptionList(Pageable pageable) {
        return roomExtraOptionRepository.findAllByIsDeleted(false, pageable).stream().toList();
    }

    @Transactional
    public RoomExtraOption modifyRoomExtraOption(RoomExtraOption roomExtraOption, Long id) {
        RoomExtraOption roomExtraOptionEntity = roomExtraOptionRepository.findById(id).orElseThrow(() -> new BusinessException(RoomTypeErrorCode.ROOM_EXTRA_OPTION_NOT_FOUND));
        roomExtraOptionEntity.modifyRoomExtraOption(roomExtraOption);
        return roomExtraOptionEntity;
    }

    @Transactional
    public RoomExtraOption saveRoomExtraOption(RoomExtraOption roomExtraOption) {
        return roomExtraOptionRepository.save(roomExtraOption);
    }

    @Transactional
    public RoomExtraOptionFile saveRoomExtraOptionFile(RoomExtraOptionFile roomExtraOptionFile) {
        return roomExtraOptionFileRepository.save(roomExtraOptionFile);
    }

    public RoomExtraOptionFile findRoomExtraOptionFile(RoomExtraOption roomExtraOption) {
        return roomExtraOptionFileRepository.findByRoomExtraOption(roomExtraOption).orElse(null);
    }

    @Transactional
    public RoomExtraOption deleteRoomExtraOption(Long id) {
        RoomExtraOption roomExtraOption = roomExtraOptionRepository.findById(id).orElseThrow(() -> new BusinessException(RoomTypeErrorCode.ROOM_EXTRA_OPTION_NOT_FOUND));
        roomExtraOption.deleteRoomExtraOption();
        return roomExtraOption;
    }

    public RoomExtraOption findRoomAddOptions(Long id) {
        return roomExtraOptionRepository.findById(id).orElseThrow(() -> new BusinessException(RoomTypeErrorCode.ROOM_EXTRA_OPTION_NOT_FOUND));
    }
}
