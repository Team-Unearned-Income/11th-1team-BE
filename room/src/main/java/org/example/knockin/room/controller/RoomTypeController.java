package org.example.knockin.room.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.api.CommonResponse;
import org.example.knockin.room.dto.MetaRoomTypesDto.Response;
import org.example.knockin.room.service.impl.RoomTypeServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RoomTypeController {

    private final RoomTypeServiceImpl roomTypeService;

    @GetMapping("/meta/room-types")
    @Operation(summary = "방 유형 메타데이터 조회")
    public CommonResponse<Response> findRoomTypes() {
        return CommonResponse.status(HttpStatus.OK).body(roomTypeService.findAllRoomTypesIsDeletedIsFalse());
    }
}
