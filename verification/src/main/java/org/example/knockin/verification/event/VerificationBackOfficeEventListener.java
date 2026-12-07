package org.example.knockin.verification.event;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.dto.BoVerificationApproveListDto;
import org.example.knockin.verification.dto.BoVerificationCancelListDto;
import org.example.knockin.verification.dto.BoVerificationDto;
import org.example.knockin.verification.dto.BoVerificationWaitingListDto;
import org.example.knockin.verification.service.impl.AuthenticationServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VerificationBackOfficeEventListener {
    private final AuthenticationServiceImpl authenticationService;

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindVerificationApproves event) {
        event.complete(BoVerificationApproveListDto.Response.builder()
                .employeeAuth(authenticationService.findVerificationApproves(event.getPageable())).build());
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindVerificationCancels event) {
        event.complete(BoVerificationCancelListDto.Response.builder()
                .employeeAuth(authenticationService.findVerificationCancels(event.getPageable())).build());
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindVerificationsList event) {
        event.complete(BoVerificationWaitingListDto.Response.builder()
                .employeeAuth(authenticationService.findVerificationsList(event.getPageable())).build());
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindVerifications event) {
        event.complete(authenticationService.findVerifications(event.getId()));
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.SaveVerifications event) {
        authenticationService.saveVerifications(event.getId());
        event.complete(BoVerificationDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.DeleteVerifications event) {
        authenticationService.deleteVerifications(event.getId(), event.getRejectReason());
        event.complete(BoVerificationDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }
}
