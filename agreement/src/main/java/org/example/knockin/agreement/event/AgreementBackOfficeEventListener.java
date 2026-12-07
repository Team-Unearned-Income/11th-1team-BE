package org.example.knockin.agreement.event;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.dto.BoTermsDto;
import org.example.knockin.agreement.dto.BoTermsListDto;
import org.example.knockin.agreement.dto.BoTypeTermsDto;
import org.example.knockin.agreement.dto.BoTypeTermsListDto;
import org.example.knockin.agreement.service.AgreementService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AgreementBackOfficeEventListener {
    private final AgreementService agreementService;

    @EventListener
    public void handle(AgreementBackOfficeEvents.SaveTerms event) {
        agreementService.saveAgreement(event.getRequest());
        event.complete(BoTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.ModifyTerms event) {
        agreementService.modifyTemporaryAgreement(event.getRequest(), event.getTermsId());
        event.complete(BoTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.FindTermsList event) {
        List<BoTermsListDto.Response.TermsItem> termsItemList = agreementService.findAgreementList(
                event.getPageable(), event.getRequest().getAgreementTypeId());
        event.complete(BoTermsListDto.Response.builder().terms(termsItemList).build());
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.FindTerms event) {
        event.complete(agreementService.findBoAgreement(event.getTermsId()));
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.DeleteTerms event) {
        agreementService.deleteAgreement(event.getTermsId());
        event.complete(BoTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.ModifyLastTerms event) {
        agreementService.modifyAgreement(event.getRequest(), event.getTermsId());
        event.complete(BoTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.FindTypeTermsList event) {
        event.complete(BoTypeTermsListDto.Response.builder().termTypes(agreementService.findTypeTermsList()).build());
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.ModifyTermType event) {
        agreementService.modifyAgreementType(event.getTermTypeId(), event.getRequest());
        event.complete(BoTypeTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.SaveTermType event) {
        agreementService.saveTermType(event.getRequest());
        event.complete(BoTypeTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.DeleteTermType event) {
        agreementService.deleteTermType(event.getTermTypeId());
        event.complete(BoTypeTermsDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }
}
