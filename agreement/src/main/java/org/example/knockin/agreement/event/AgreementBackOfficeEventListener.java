package org.example.knockin.agreement.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.service.impl.AgreementBackOfficeService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AgreementBackOfficeEventListener {
    private final AgreementBackOfficeService service;

    @EventListener
    public void handle(AgreementBackOfficeEvents.SaveTerms event) {
        event.complete(service.saveTerms(event.getRequest()));
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.ModifyTerms event) {
        event.complete(service.modifyTerms(event.getRequest(), event.getTermsId()));
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.FindTermsList event) {
        event.complete(service.findTermsList(event.getPageable(), event.getRequest()));
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.FindTerms event) {
        event.complete(service.findTerms(event.getTermsId()));
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.DeleteTerms event) {
        event.complete(service.deleteTerms(event.getTermsId()));
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.ModifyLastTerms event) {
        event.complete(service.modifyLastTerms(event.getRequest(), event.getTermsId()));
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.FindTypeTermsList event) {
        event.complete(service.findTypeTermsList());
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.ModifyTermType event) {
        event.complete(service.modifyTermType(event.getTermTypeId(), event.getRequest()));
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.SaveTermType event) {
        event.complete(service.saveTermType(event.getRequest()));
    }

    @EventListener
    public void handle(AgreementBackOfficeEvents.DeleteTermType event) {
        event.complete(service.deleteTermType(event.getTermTypeId()));
    }
}
