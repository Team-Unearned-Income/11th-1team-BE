package org.example.knockin.room.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.room.dto.BoRoomAddOptionDetailDto;
import org.example.knockin.room.dto.BoRoomAddOptionDto;
import org.example.knockin.room.dto.BoRoomAddOptionListDto;
import org.example.knockin.room.dto.BoRoomTypeDetailDto;
import org.example.knockin.room.dto.BoRoomTypeDto;
import org.example.knockin.room.dto.BoRoomTypeListDto;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public final class RoomBackOfficeEvents {
    private RoomBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class SaveRoomType extends SynchronousQueryEvent<BoRoomTypeDto.Response> {
        private final BoRoomTypeDto.Request request;
        private final MultipartFile file;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindRoomTypeList extends SynchronousQueryEvent<BoRoomTypeListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyRoomType extends SynchronousQueryEvent<BoRoomTypeDto.Response> {
        private final BoRoomTypeDto.Request request;
        private final Long roomTypeId;
        private final MultipartFile file;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteRoomType extends SynchronousQueryEvent<BoRoomTypeDto.Response> {
        private final Long roomTypeId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindRoomType extends SynchronousQueryEvent<BoRoomTypeDetailDto.Response> {
        private final Long roomTypeId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class SaveRoomAddOptions extends SynchronousQueryEvent<BoRoomAddOptionDto.Response> {
        private final BoRoomAddOptionDto.Request request;
        private final MultipartFile file;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindRoomAddOptionsList extends SynchronousQueryEvent<BoRoomAddOptionListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyRoomAddOptions extends SynchronousQueryEvent<BoRoomAddOptionDto.Response> {
        private final BoRoomAddOptionDto.Request request;
        private final Long id;
        private final MultipartFile file;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteRoomAddOptions extends SynchronousQueryEvent<BoRoomAddOptionDto.Response> {
        private final Long id;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindRoomAddOptions extends SynchronousQueryEvent<BoRoomAddOptionDetailDto.Response> {
        private final Long id;
    }
}
