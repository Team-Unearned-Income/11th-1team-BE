package org.example.knockin.room.service.impl;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.springframework.data.domain.Pageable;
import org.example.knockin.room.event.RoomBackOfficeEvents;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.event.FileNamesQueryEvent;
import org.example.knockin.meta.event.FileUploadEvent;
import org.example.knockin.room.dto.BoRoomAddOptionDetailDto;
import org.example.knockin.room.dto.BoRoomAddOptionDto;
import org.example.knockin.room.dto.BoRoomAddOptionListDto;
import org.example.knockin.room.dto.BoRoomTypeDetailDto;
import org.example.knockin.room.dto.BoRoomTypeDto;
import org.example.knockin.room.dto.BoRoomTypeListDto;
import org.example.knockin.room.entity.RoomExtraOption;
import org.example.knockin.room.entity.RoomExtraOptionFile;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.room.entity.RoomTypeFile;
import org.example.knockin.room.service.impl.RoomExtraOptionServiceImpl;
import org.example.knockin.room.service.impl.RoomTypeServiceImpl;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class RoomBackOfficeService {
    private final RoomTypeServiceImpl roomTypeService;
    private final RoomExtraOptionServiceImpl roomExtraOptionService;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public BoRoomTypeDto.Response saveRoomType(BoRoomTypeDto.Request request, MultipartFile file) {
        RoomType roomType = roomTypeService.saveRoomType(RoomType.builder().name(request.getName()).build());
        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            roomTypeService.saveRoomTypeFile(RoomTypeFile.builder().roomType(roomType).fileId(fileId).build());
        }
        return BoRoomTypeDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoRoomTypeListDto.Response findRoomTypeList(Pageable pageable) {
        List<BoRoomTypeListDto.Response.RoomTypeItem> roomTypeItemList = roomTypeService.findRoomTypeList(pageable)
                .stream().map(item -> BoRoomTypeListDto.Response.RoomTypeItem.builder()
                        .id(item.getId()).name(item.getName()).build())
                .toList();
        return BoRoomTypeListDto.Response.builder().roomType(roomTypeItemList).build();
    }

    @Transactional
    public BoRoomTypeDto.Response modifyRoomType(BoRoomTypeDto.Request request, Long roomTypeId, MultipartFile file) {
        RoomType roomType = roomTypeService.findRoomType(roomTypeId);
        roomTypeService.modifyRoomType(RoomType.builder().name(request.getName()).build(), roomTypeId);

        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            RoomTypeFile roomTypeFile = roomTypeService.findRoomTypeFile(roomType);
            if (roomTypeFile != null) {
                roomTypeFile.modifyFile(fileId);
            } else {
                roomTypeService.saveRoomTypeFile(RoomTypeFile.builder()
                        .fileId(fileId)
                        .roomType(roomType)
                        .build());
            }
        }

        return BoRoomTypeDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoRoomTypeDto.Response deleteRoomType(Long roomTypeId) {
        roomTypeService.deleteRoomType(roomTypeId);
        return BoRoomTypeDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoRoomTypeDetailDto.Response findRoomType(Long roomTypeId) {
        RoomType roomType = roomTypeService.findRoomType(roomTypeId);
        RoomTypeFile roomTypeFile = roomTypeService.findRoomTypeFile(roomType);
        String image = roomTypeFile == null ? null : findImage(roomTypeFile.getFileId());
        return BoRoomTypeDetailDto.Response.builder().id(roomType.getId()).name(roomType.getName()).image(image).build();
    }

    @Transactional
    public BoRoomAddOptionDto.Response saveRoomAddOptions(BoRoomAddOptionDto.Request request, MultipartFile file) {
        RoomExtraOption roomExtraOption = roomExtraOptionService.saveRoomExtraOption(
                RoomExtraOption.builder().name(request.getName()).build());
        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            roomExtraOptionService.saveRoomExtraOptionFile(RoomExtraOptionFile.builder()
                    .roomExtraOption(roomExtraOption).fileId(fileId).build());
        }
        return BoRoomAddOptionDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoRoomAddOptionListDto.Response findRoomAddOptionsList(Pageable pageable) {
        List<BoRoomAddOptionListDto.Response.RoomAddOptionItem> roomAddOptionItemList = roomExtraOptionService
                .findRoomExtraOptionList(pageable).stream()
                .map(item -> BoRoomAddOptionListDto.Response.RoomAddOptionItem.builder()
                        .id(item.getId()).name(item.getName()).build())
                .toList();
        return BoRoomAddOptionListDto.Response.builder().roomAddOptionItem(roomAddOptionItemList).build();
    }

    @Transactional
    public BoRoomAddOptionDto.Response modifyRoomAddOptions(BoRoomAddOptionDto.Request request, Long id, MultipartFile file) {
        RoomExtraOption roomExtraOption = roomExtraOptionService.findRoomAddOptions(id);
        roomExtraOptionService.modifyRoomExtraOption(RoomExtraOption.builder().name(request.getName()).build(), id);

        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            RoomExtraOptionFile roomExtraOptionFile = roomExtraOptionService.findRoomExtraOptionFile(roomExtraOption);
            if (roomExtraOptionFile != null) {
                roomExtraOptionFile.modifyFile(fileId);
            } else {
                roomExtraOptionService.saveRoomExtraOptionFile(RoomExtraOptionFile.builder()
                        .fileId(fileId)
                        .roomExtraOption(roomExtraOption)
                        .build());
            }
        }

        return BoRoomAddOptionDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoRoomAddOptionDto.Response deleteRoomAddOptions(Long id) {
        roomExtraOptionService.deleteRoomExtraOption(id);
        return BoRoomAddOptionDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoRoomAddOptionDetailDto.Response findRoomAddOptions(Long id) {
        RoomExtraOption roomExtraOption = roomExtraOptionService.findRoomAddOptions(id);
        RoomExtraOptionFile roomExtraOptionFile = roomExtraOptionService.findRoomExtraOptionFile(roomExtraOption);
        String image = roomExtraOptionFile == null ? null : findImage(roomExtraOptionFile.getFileId());
        return BoRoomAddOptionDetailDto.Response.builder()
                .id(roomExtraOption.getId()).name(roomExtraOption.getName()).image(image).build();
    }

    private String findImage(Long fileId) {
        if (fileId == null) {
            return null;
        }
        return new FileNamesQueryEvent(List.of(fileId)).publish(publisher).get(fileId);
    }
}
