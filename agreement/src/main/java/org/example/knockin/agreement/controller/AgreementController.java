package org.example.knockin.agreement.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.dto.TermsDetailDto;
import org.example.knockin.agreement.dto.TermsListDto.Response;
import org.example.knockin.agreement.service.AgreementService;
import org.example.knockin.global.api.CommonResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AgreementController {

    private final AgreementService agreementService;

    @GetMapping("/terms")
    @Operation(summary = "약관 목록 조회")
    public CommonResponse<Response> findTermList() {
        return CommonResponse.status(HttpStatus.OK).body(agreementService.findTermList());
    }

    @GetMapping("/terms/{termsId}")
    @Operation(summary = "약관 상세 조회")
    public CommonResponse<TermsDetailDto.Response> findTerm(@PathVariable Long termsId) {
        return CommonResponse.status(HttpStatus.OK).body(agreementService.findUserAgreement(termsId));
    }
}
