package org.example.knockin.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.member.controller.BlockController;
import org.example.knockin.member.dto.BlockDto;
import org.example.knockin.member.service.impl.BlockServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class BlockControllerTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deleteBlockBindsPathVariableAndCallsService() throws Exception {
        BlockServiceImpl service = mock(BlockServiceImpl.class);
        PrincipalDetails principal = mock(PrincipalDetails.class);
        when(principal.getMemberId()).thenReturn(7L);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of()));
        when(service.deleteBlock(7L, 21L)).thenReturn(
                BlockDto.Response.builder().updatedAt(LocalDateTime.now()).build());

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BlockController(service))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();

        mvc.perform(delete("/blocks/21"))
                .andExpect(status().isOk());
        verify(service).deleteBlock(7L, 21L);
    }
}
