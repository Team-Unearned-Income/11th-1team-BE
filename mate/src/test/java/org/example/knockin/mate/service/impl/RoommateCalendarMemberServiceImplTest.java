package org.example.knockin.mate.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.ArgumentMatchers.any;

import java.util.List;
import org.example.knockin.mate.event.DailyCalendarMemberDto;
import org.example.knockin.mate.repository.RoommateCalendarMemberRepository;
import org.example.knockin.mate.repository.row.DailyCalendarMemberRow;
import org.example.knockin.member.event.MemberNamesQueryEvent;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class RoommateCalendarMemberServiceImplTest {
    @Mock
    private RoommateCalendarMemberRepository repository;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private RoommateCalendarMemberServiceImpl service;

    @Test
    void combinesNamesInOneEventAndPreservesParticipantsWithMissingNames() {
        given(repository.findDailyCalendarMembers(List.of(10L, 20L))).willReturn(List.of(
                new DailyCalendarMemberRow(10L, 1L),
                new DailyCalendarMemberRow(10L, 2L),
                new DailyCalendarMemberRow(20L, 1L),
                new DailyCalendarMemberRow(20L, 3L)));
        doAnswer(invocation -> {
            MemberNamesQueryEvent event = invocation.getArgument(0);
            assertThat(event.getMemberIds()).containsExactly(1L, 2L, 3L);
            event.complete(List.of(new MemberWithNameRow(2L, null), new MemberWithNameRow(1L, "최신 이름")));
            return null;
        }).when(publisher).publishEvent(any(MemberNamesQueryEvent.class));

        assertThat(service.findDailyCalendarMembers(List.of(10L, 20L))).containsExactly(
                new DailyCalendarMemberDto(10L, 1L, "최신 이름"),
                new DailyCalendarMemberDto(10L, 2L, null),
                new DailyCalendarMemberDto(20L, 1L, "최신 이름"),
                new DailyCalendarMemberDto(20L, 3L, null));
        verify(publisher).publishEvent(any(MemberNamesQueryEvent.class));
    }

    @Test
    void skipsMemberQueryWhenThereAreNoParticipants() {
        given(repository.findDailyCalendarMembers(List.of(10L))).willReturn(List.of());

        assertThat(service.findDailyCalendarMembers(List.of(10L))).isEmpty();
        verifyNoInteractions(publisher);
    }
}
