package org.example.knockin.controller;

import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.verification.entity.LoginProviderType;
import org.example.knockin.meta.controller.UtilsController;
import org.example.knockin.meta.dto.PresignedUrlDto;
import org.example.knockin.meta.service.impl.AppVersionServiceImpl;
import org.example.knockin.meta.service.impl.AuthEmailServiceImpl;
import org.example.knockin.meta.service.impl.FaqServiceImpl;
import org.example.knockin.meta.service.impl.MetaServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UtilsControllerTest {
    @Test
    void presignedUploadUsesAuthenticatedMemberId() throws Exception {
        Long memberId = 42L;
        MetaServiceImpl metaService = mock(MetaServiceImpl.class);
        when(metaService.presignedUploadUrl(any(PresignedUrlDto.Request.class), eq(memberId)))
                .thenReturn(new PresignedUrlDto.Response(List.of()));
        UtilsController controller = new UtilsController(
                metaService, mock(FaqServiceImpl.class), mock(AppVersionServiceImpl.class), mock(AuthEmailServiceImpl.class));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
        PrincipalDetails principal = new PrincipalDetails(
                new MemberPrincipalDto(memberId, "provider-id", LoginProviderType.KAKAO, MemberRole.USER));
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities()));

        try {
            mvc.perform(post("/presigned-url")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"fileInfoList":[{"originalFilename":"room.jpg","contentType":"image/jpeg"}]}
                                    """))
                    .andExpect(status().isOk());
            verify(metaService).presignedUploadUrl(any(PresignedUrlDto.Request.class), eq(memberId));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
