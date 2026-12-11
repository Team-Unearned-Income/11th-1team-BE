package org.example.knockin.verification.service.impl;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.dto.BoVerificationApproveListDto;
import org.example.knockin.verification.dto.BoVerificationCancelListDto;
import org.example.knockin.verification.dto.BoVerificationDto;
import org.example.knockin.verification.dto.BoVerificationWaitingDetailDto;
import org.example.knockin.verification.dto.BoVerificationWaitingListDto;
import org.example.knockin.verification.service.impl.AuthenticationServiceImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VerificationBackOfficeService {
    private final AuthenticationServiceImpl authenticationService;

    @Transactional(readOnly = true)
    public BoVerificationApproveListDto.Response findVerificationApproves(Pageable pageable) {
        return BoVerificationApproveListDto.Response.builder()
                .employeeAuth(authenticationService.findVerificationApproves(pageable)).build();
    }

    @Transactional(readOnly = true)
    public BoVerificationCancelListDto.Response findVerificationCancels(Pageable pageable) {
        return BoVerificationCancelListDto.Response.builder()
                .employeeAuth(authenticationService.findVerificationCancels(pageable)).build();
    }

    @Transactional(readOnly = true)
    public BoVerificationWaitingListDto.Response findVerificationsList(Pageable pageable) {
        return BoVerificationWaitingListDto.Response.builder()
                .employeeAuth(authenticationService.findVerificationsList(pageable)).build();
    }

    @Transactional(readOnly = true)
    public BoVerificationWaitingDetailDto.Response findVerifications(Long id) {
        return authenticationService.findVerifications(id);
    }

    @Transactional
    public BoVerificationDto.Response saveVerifications(Long id) {
        authenticationService.saveVerifications(id);
        return BoVerificationDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public BoVerificationDto.Response deleteVerifications(Long id, String rejectReason) {
        authenticationService.deleteVerifications(id, rejectReason);
        return BoVerificationDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }
}
