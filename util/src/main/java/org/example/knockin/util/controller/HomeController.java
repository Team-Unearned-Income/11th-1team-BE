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
    @Operation(description = "홈 화면 조회 (최초 조회시 사용, 캘린더 재로딩은 `GET /me/calendar/upcoming` 참고)")
    public CommonResponse<HomeDto.Response> getHome(@AuthenticationPrincipal AuthenticatedMember member) {
        Response response = homeService.home(member.getMemberId());
        return CommonResponse.status(HttpStatus.OK).body(response);
    }
}
