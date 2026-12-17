package org.example.knockin.util.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.api.CommonResponse;
import org.example.knockin.global.auth.dto.AuthenticatedMember;
import org.example.knockin.util.dto.HomeDto;
import org.example.knockin.util.dto.HomeDto.Response;
import org.example.knockin.util.service.impl.HomeServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HomeController {

    private final HomeServiceImpl homeService;

    @GetMapping("/home")
    @Operation(summary = "홈 화면 조회",
            description = "룸메이트 정보, 다가오는 일정 최대 3건과 2주 달력 미리보기를 조회합니다. "
                    + "다가오는 일정만 다시 조회할 때는 `GET /roommates/me/calendar/upcoming`을 사용합니다.")
    public CommonResponse<HomeDto.Response> getHome(@AuthenticationPrincipal AuthenticatedMember member) {
        Response response = homeService.home(member.getMemberId());
        return CommonResponse.status(HttpStatus.OK).body(response);
    }
}
