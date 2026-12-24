package org.example.knockin.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.util.controller.BackOfficeController;
import org.example.knockin.util.service.impl.BackOfficeServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class BackOfficeControllerTest {

    @Test
    void memberDetailBindsPathVariable() throws Exception {
        BackOfficeServiceImpl service = mock(BackOfficeServiceImpl.class);
        when(service.findMember(25L)).thenReturn(BoMemberDetailDto.Response.builder().id(25L).build());
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BackOfficeController(service)).build();

        mvc.perform(get("/bo/member/25"))
                .andExpect(status().isOk());
        verify(service).findMember(25L);
    }
}
