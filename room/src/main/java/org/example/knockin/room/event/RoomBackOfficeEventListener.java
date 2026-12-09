package org.example.knockin.room.event;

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
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
public class RoomBackOfficeEventListener {
    private final RoomTypeServiceImpl roomTypeService;
    private final RoomExtraOptionServiceImpl roomExtraOptionService;
    private final ApplicationEventPublisher publisher;

    @EventListener
    public void handle(RoomBackOfficeEvents.SaveRoomType event) {
        MultipartFile file = event.getFile();
        RoomType roomType = roomTypeService.saveRoomType(RoomType.builder().name(event.getRequest().getName()).build());
        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            roomTypeService.saveRoomTypeFile(RoomTypeFile.builder().roomType(roomType).fileId(fileId).build());
        }
        event.complete(BoRoomTypeDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.FindRoomTypeList event) {
        List<BoRoomTypeListDto.Response.RoomTypeItem> roomTypeItemList = roomTypeService.findRoomTypeList(event.getPageable())
                .stream().map(item -> BoRoomTypeListDto.Response.RoomTypeItem.builder()
                        .id(item.getId()).name(item.getName()).build())
                .toList();
        event.complete(BoRoomTypeListDto.Response.builder().roomType(roomTypeItemList).build());
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.ModifyRoomType event) {
        Long roomTypeId = event.getRoomTypeId();
        MultipartFile file = event.getFile();
        RoomType roomType = roomTypeService.findRoomType(roomTypeId);
        roomTypeService.modifyRoomType(RoomType.builder().name(event.getRequest().getName()).build(), roomTypeId);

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

        event.complete(BoRoomTypeDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.DeleteRoomType event) {
        roomTypeService.deleteRoomType(event.getRoomTypeId());
        event.complete(BoRoomTypeDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.FindRoomType event) {
        RoomType roomType = roomTypeService.findRoomType(event.getRoomTypeId());
        RoomTypeFile roomTypeFile = roomTypeService.findRoomTypeFile(roomType);
        String image = roomTypeFile == null ? null : findImage(roomTypeFile.getFileId());
        event.complete(BoRoomTypeDetailDto.Response.builder().id(roomType.getId()).name(roomType.getName()).image(image).build());
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.SaveRoomAddOptions event) {
        MultipartFile file = event.getFile();
        RoomExtraOption roomExtraOption = roomExtraOptionService.saveRoomExtraOption(
                RoomExtraOption.builder().name(event.getRequest().getName()).build());
        if (file != null && !file.isEmpty()) {
            Long fileId = new FileUploadEvent(file, FileType.ETC).publish(publisher);
            roomExtraOptionService.saveRoomExtraOptionFile(RoomExtraOptionFile.builder()
                    .roomExtraOption(roomExtraOption).fileId(fileId).build());
        }
        event.complete(BoRoomAddOptionDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.FindRoomAddOptionsList event) {
        List<BoRoomAddOptionListDto.Response.RoomAddOptionItem> roomAddOptionItemList = roomExtraOptionService
                .findRoomExtraOptionList(event.getPageable()).stream()
                .map(item -> BoRoomAddOptionListDto.Response.RoomAddOptionItem.builder()
                        .id(item.getId()).name(item.getName()).build())
                .toList();
        event.complete(BoRoomAddOptionListDto.Response.builder().roomAddOptionItem(roomAddOptionItemList).build());
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.ModifyRoomAddOptions event) {
        Long id = event.getId();
        MultipartFile file = event.getFile();
        RoomExtraOption roomExtraOption = roomExtraOptionService.findRoomAddOptions(id);
        roomExtraOptionService.modifyRoomExtraOption(RoomExtraOption.builder().name(event.getRequest().getName()).build(), id);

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

        event.complete(BoRoomAddOptionDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.DeleteRoomAddOptions event) {
        roomExtraOptionService.deleteRoomExtraOption(event.getId());
        event.complete(BoRoomAddOptionDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(RoomBackOfficeEvents.FindRoomAddOptions event) {
        RoomExtraOption roomExtraOption = roomExtraOptionService.findRoomAddOptions(event.getId());
        RoomExtraOptionFile roomExtraOptionFile = roomExtraOptionService.findRoomExtraOptionFile(roomExtraOption);
        String image = roomExtraOptionFile == null ? null : findImage(roomExtraOptionFile.getFileId());
        event.complete(BoRoomAddOptionDetailDto.Response.builder()
                .id(roomExtraOption.getId()).name(roomExtraOption.getName()).image(image).build());
    }

    private String findImage(Long fileId) {
        if (fileId == null) {
            return null;
        }
        return new FileNamesQueryEvent(List.of(fileId)).publish(publisher).get(fileId);
    }
}
