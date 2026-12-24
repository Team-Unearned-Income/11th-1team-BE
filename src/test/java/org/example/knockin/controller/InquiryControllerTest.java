package org.example.knockin.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.example.knockin.global.auth.dto.AuthenticatedMember;
import org.example.knockin.inquiry.controller.InquirieController;
import org.example.knockin.inquiry.dto.InquiryDetailDto;
import org.example.knockin.inquiry.service.impl.InquiryServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class InquiryControllerTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void inquiryDetailBindsPathVariable() throws Exception {
        InquiryServiceImpl service = mock(InquiryServiceImpl.class);
        AuthenticatedMember principal = mock(AuthenticatedMember.class);
        when(principal.getMemberId()).thenReturn(3L);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of()));
        when(service.findInquiry(2L, 3L)).thenReturn(InquiryDetailDto.Response.builder().build());

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new InquirieController(service))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();

        mvc.perform(get("/inquiries/2"))
                .andExpect(status().isOk());
        verify(service).findInquiry(2L, 3L);
    }
}
