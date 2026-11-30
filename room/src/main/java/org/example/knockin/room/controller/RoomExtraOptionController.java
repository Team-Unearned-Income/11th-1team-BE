package org.example.knockin.room.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.api.CommonResponse;
import org.example.knockin.room.dto.MetaRoomAddOptionsDto.Response;
import org.example.knockin.room.service.impl.RoomExtraOptionServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RoomExtraOptionController {

    private final RoomExtraOptionServiceImpl roomExtraOptionService;

    @GetMapping("/meta/room-add-options")
    @Operation(summary = "방 추가 옵션 메타데이터 조회")
    public CommonResponse<Response> findRoomAddOptions() {
        return CommonResponse.status(HttpStatus.OK).body(roomExtraOptionService.findAllActiveRoomExtraOptions());
    }
}
