package org.example.knockin.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.example.knockin.board.controller.RoomMateController;
import org.example.knockin.board.service.RoommateBoardService;
import org.example.knockin.board.service.impl.RoommateBoardServiceImpl;
import org.example.knockin.declaration.dto.MemberReportDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.mate.event.RoommateMatchingEventListener;
import org.example.knockin.mate.service.RoommateMatchingService;
import org.example.knockin.support.ChatEventTestPublisher;
import org.example.knockin.util.dto.MatchDetailDto;
import org.example.knockin.util.dto.MatchDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

class BoardMatchingControllerTest {
    private final RoommateMatchingService matching = mock(RoommateMatchingService.class);
    private RoommateBoardService boards;
    private PrincipalDetails principal;
    private MockMvc mvc;
    private ChatEventTestPublisher events;

    @BeforeEach
    void setUp() {
        events = new ChatEventTestPublisher(new RoommateMatchingEventListener(matching));
        boards = spy(new RoommateBoardServiceImpl(null, null, null, null, null, null, events));
        mvc = MockMvcBuilders.standaloneSetup(new RoomMateController(boards))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver(), new HandlerMethodArgumentResolver() {
                    public boolean supportsParameter(MethodParameter parameter) {
                        return parameter.getParameterType() == PrincipalDetails.class;
                    }
                    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer container,
                            NativeWebRequest request, WebDataBinderFactory binder) {
                        return principal;
                    }
                }).build();
    }

    @AfterEach
    void closeEvents() {
        events.close();
    }

    @Test
    void anonymousMatchingListRetainsItsRouteAndNullableRequester() throws Exception {
        when(matching.findMatchingList(isNull(), any())).thenReturn(new SliceImpl<>(List.of(), PageRequest.of(0, 20), false));
        mvc.perform(get("/roommate/matches").param("size", "10")).andExpect(status().isOk());
        verify(matching).findMatchingList(isNull(), any());
        verify(boards).findMatchingList(isNull(), any());
    }

    @Test
    void matchingActionsRetainAuthenticatedRequesterAndTargetOrder() throws Exception {
        principal = mock(PrincipalDetails.class);
        when(principal.getMemberId()).thenReturn(42L);
        when(matching.findMatchingDetail(7L, 42L)).thenReturn(MatchDetailDto.Response.builder().build());
        when(matching.likeMatching(42L, 7L)).thenReturn(new MatchDto.Response(LocalDateTime.now()));
        when(matching.reportMatching(eq(42L), eq(7L), any())).thenReturn(new MemberReportDto.Response(LocalDateTime.now()));
        mvc.perform(get("/roommate/matches/7")).andExpect(status().isOk());
        mvc.perform(post("/roommate/matches/7/likes")).andExpect(status().isOk());
        mvc.perform(post("/roommate/matches/7/reports").contentType(MediaType.APPLICATION_JSON)
                .content("{\"contents\":\"신고 사유\"}")).andExpect(status().isOk());
        verify(matching).findMatchingDetail(7L, 42L);
        verify(matching).likeMatching(42L, 7L);
        verify(matching).reportMatching(eq(42L), eq(7L), any());
        verify(boards).findMatchingDetail(7L, 42L);
        verify(boards).likeMatching(42L, 7L);
        verify(boards).reportMatching(eq(42L), eq(7L), any());
    }

    @Test
    void matchingServiceFailurePropagatesThroughTheSynchronousEvent() {
        var failure = new BusinessException(
                MemberErrorCode.MEMBER_NOT_FOUND);
        when(matching.findMatchingDetail(7L, null)).thenThrow(failure);
        Assertions.assertThatThrownBy(() -> mvc.perform(get("/roommate/matches/7")))
                .hasRootCause(failure);
        verify(matching).findMatchingDetail(7L, null);
        verify(boards).findMatchingDetail(7L, null);
    }

    @Test
    void invalidReportIsRejectedBeforeDispatchingToMatchingService() throws Exception {
        principal = mock(PrincipalDetails.class);
        mvc.perform(post("/roommate/matches/7/reports").contentType(MediaType.APPLICATION_JSON)
                .content("{\"contents\":\"\"}")).andExpect(status().isBadRequest());
        verifyNoInteractions(matching, boards);
    }

    @Test
    void fixedScoreRouteDoesNotResolveAsMemberId() throws Exception {
        mvc.perform(get("/roommate/matches/score")).andExpect(status().isOk());
        verifyNoInteractions(matching, boards);
    }

    @Test
    void boardListRemainsOwnedByBoardController() throws Exception {
        doReturn(new SliceImpl<>(List.of(), PageRequest.of(0, 20), false))
                .when(boards).getBoardList(any(), any(), isNull());
        mvc.perform(get("/roommate/boards")).andExpect(status().isOk());
        verify(boards).getBoardList(any(), any(), isNull());
        verifyNoInteractions(matching);
    }
}
