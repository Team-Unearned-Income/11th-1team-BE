package org.example.knockin.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.stream.Stream;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.mate.controller.RoomMatesController;
import org.example.knockin.mate.dto.CalendarSaveCategoryDto;
import org.example.knockin.mate.service.impl.MyRoomMateServiceImpl;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class RoommateCalendarCategoryControllerTest {
    private final MyRoomMateServiceImpl service = mock(MyRoomMateServiceImpl.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        PrincipalDetails principal = new PrincipalDetails(new MemberPrincipalDto(42L, "test", LoginProviderType.KAKAO, MemberRole.USER));
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities()));
        mvc = MockMvcBuilders.standaloneSetup(new RoomMatesController(service))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver()).build();
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void creationPassesAuthenticatedMemberId() throws Exception {
        mvc.perform(post("/roommates/me/calendar/categories").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"장보기\",\"colorId\":5}"))
                .andExpect(status().isOk());
        verify(service).createCalendarType(any(CalendarSaveCategoryDto.Request.class), eq(42L));
    }

    @Test
    void creationAcceptsMaximumLengthName() throws Exception {
        mvc.perform(post("/roommates/me/calendar/categories").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + "가".repeat(50) + "\",\"colorId\":1}"))
                .andExpect(status().isOk());
        verify(service).createCalendarType(any(CalendarSaveCategoryDto.Request.class), eq(42L));
    }

    @ParameterizedTest
    @MethodSource("invalidRequests")
    void rejectsInvalidCategoryBeforeInvokingService(String body) throws Exception {
        mvc.perform(post("/roommates/me/calendar/categories").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    private static Stream<String> invalidRequests() {
        return Stream.of(
                "{\"name\":null,\"colorId\":5}",
                "{\"name\":\"장보기\",\"colorId\":null}",
                "{\"colorId\":5}",
                "{\"name\":\"\",\"colorId\":5}",
                "{\"name\":\"   \",\"colorId\":5}",
                "{\"name\":\"" + "가".repeat(51) + "\",\"colorId\":5}",
                "{\"name\":\"장보기\"}",
                "{\"name\":\"장보기\",\"colorId\":0}",
                "{\"name\":\"장보기\",\"colorId\":-1}"
        );
    }
}
