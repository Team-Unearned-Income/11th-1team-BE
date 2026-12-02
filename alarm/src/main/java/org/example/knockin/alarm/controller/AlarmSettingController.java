package org.example.knockin.alarm.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.dto.AlarmSettingDto;
import org.example.knockin.alarm.dto.MyNotificationSettingsDto.Response;
import org.example.knockin.alarm.service.impl.NotificationSettingServiceImpl;
import org.example.knockin.global.api.CommonResponse;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AlarmSettingController {

    private final NotificationSettingServiceImpl notificationSettingService;

    @GetMapping("/users/me/notification-settings")
    @Operation(summary = "알림 설정 조회")
    public CommonResponse<Response> findAlarmSettingList(@AuthenticationPrincipal PrincipalDetails principalDetails) {
        return CommonResponse.status(HttpStatus.OK).body(notificationSettingService.findAlaramSettingList(principalDetails.getMember().getId()));
    }

    @PatchMapping("/users/me/notification-settings")
    @Operation(summary = "알림 설정 수정")
    public CommonResponse<AlarmSettingDto.Response> modifyAlarmSetting(@RequestBody AlarmSettingDto.Request request, @AuthenticationPrincipal PrincipalDetails principalDetails) {
        return CommonResponse.status(HttpStatus.OK).body(notificationSettingService.modifyAlarmSetting(request, principalDetails.getMember().getId()));
    }
}
