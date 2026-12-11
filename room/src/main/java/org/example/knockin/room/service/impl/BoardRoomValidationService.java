package org.example.knockin.room.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.room.service.impl.RoomExtraOptionServiceImpl;
import org.example.knockin.room.service.impl.RoomTypeServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BoardRoomValidationService {
    private final RoomTypeServiceImpl roomTypeService;
    private final RoomExtraOptionServiceImpl roomExtraOptionService;

    @Transactional(readOnly = true)
    public Long findTypeId(Long roomTypeId) {
        return roomTypeService.findRoomType(roomTypeId).getId();
    }

    @Transactional(readOnly = true)
    public List<Long> findOptionIds(List<Long> optionIds) {
        return roomExtraOptionService.findAllById(optionIds).stream().map(option -> option.getId()).toList();
    }
}
