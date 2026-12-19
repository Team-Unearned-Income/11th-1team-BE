package org.example.knockin.agreement.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.dto.BoTermsDetailDto;
import org.example.knockin.agreement.dto.BoTermsDto;
import org.example.knockin.agreement.dto.BoTermsListDto;
import org.example.knockin.agreement.dto.BoTypeTermsDto;
import org.example.knockin.agreement.dto.BoTypeTermsListDto;
import org.example.knockin.agreement.service.AgreementService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AgreementBackOfficeService {
    private final AgreementService agreementService;

    @Transactional
    public BoTermsDto.Response saveTerms(BoTermsDto.Request request) {
        agreementService.saveAgreement(request);
        return BoTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public BoTermsDto.Response modifyTerms(BoTermsDto.Request request, Long termsId) {
        agreementService.modifyTemporaryAgreement(request, termsId);
        return BoTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional(readOnly = true)
    public BoTermsListDto.Response findTermsList(Pageable pageable, BoTermsListDto.Request request) {
        List<BoTermsListDto.Response.TermsItem> termsItemList = agreementService.findAgreementList(
                pageable, request.getAgreementTypeId());
        return BoTermsListDto.Response.builder().terms(termsItemList).build();
    }

    @Transactional(readOnly = true)
    public BoTermsDetailDto.Response findTerms(Long termsId) {
        return agreementService.findBoAgreement(termsId);
    }

    @Transactional
    public BoTermsDto.Response deleteTerms(Long termsId) {
        agreementService.deleteAgreement(termsId);
        return BoTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public BoTermsDto.Response modifyLastTerms(BoTermsDto.Request request, Long termsId) {
        agreementService.modifyAgreement(request, termsId);
        return BoTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional(readOnly = true)
    public BoTypeTermsListDto.Response findTypeTermsList() {
        return BoTypeTermsListDto.Response.builder().termTypes(agreementService.findTypeTermsList()).build();
    }

    @Transactional
    public BoTypeTermsDto.Response modifyTermType(Long termTypeId, BoTypeTermsDto.Request request) {
        agreementService.modifyAgreementType(termTypeId, request);
        return BoTypeTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public BoTypeTermsDto.Response saveTermType(BoTypeTermsDto.Request request) {
        agreementService.saveTermType(request);
        return BoTypeTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public BoTypeTermsDto.Response deleteTermType(Long termTypeId) {
        agreementService.deleteTermType(termTypeId);
        return BoTypeTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }
}
