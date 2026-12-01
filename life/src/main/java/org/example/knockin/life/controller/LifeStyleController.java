package org.example.knockin.life.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.api.CommonResponse;
import org.example.knockin.life.dto.MetaLifestylePatternsDto.Response;
import org.example.knockin.life.service.impl.LifeStyleServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class LifeStyleController {
    private final LifeStyleServiceImpl lifeStyleService;

    @GetMapping("/meta/lifestyle-patterns")
    @Operation(summary = "라이프스타일 패턴 메타데이터 조회")
    public CommonResponse<Response> findLifeStylePatterns() {
        return CommonResponse.status(HttpStatus.OK).body(lifeStyleService.findLifeStylePatterns());
    }
}
