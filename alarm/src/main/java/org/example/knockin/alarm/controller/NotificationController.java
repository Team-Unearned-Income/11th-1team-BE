package org.example.knockin.alarm.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.NotificationServiceImpl;
import org.example.knockin.global.api.CommonResponse;
import org.example.knockin.meta.dto.NoticeDetailDto;
import org.example.knockin.meta.dto.NoticeListDto.Response;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationServiceImpl notificationService;

    @GetMapping("/users/me/notices")
    @Operation(summary = "공지사항 목록 조회")
    public CommonResponse<Response> findNoticeList(@PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return CommonResponse.status(HttpStatus.OK).body(notificationService.findNoticeList(pageable));
    }

    @GetMapping("/users/me/notices/{id}")
    @Operation(summary = "공지사항 상세 조회")
    public CommonResponse<NoticeDetailDto.Response> findNotice(@PathVariable Long id) {
        return CommonResponse.status(HttpStatus.OK).body(notificationService.findNotification(id));
    }
}
