package org.example.knockin.util.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import org.example.knockin.mate.dto.MyRoommateCardDto;
import org.example.knockin.mate.dto.MyRoommateMonthlyCalendarListDto.CalendarDay;
import org.example.knockin.mate.event.MyRoommateEventListener;
import org.example.knockin.mate.event.MyRoommateUpcomingCalendarListDto;
import org.example.knockin.mate.service.impl.MyRoomMateServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig({HomeServiceImpl.class, MyRoommateEventListener.class})
class HomeServiceImplTest {
    @Autowired private HomeServiceImpl homeService;
    @MockitoBean private MyRoomMateServiceImpl myRoomMateService;

    @Test
    void returnsRoommateCardWithEmptyCalendarsWhenNothingIsScheduled() {
        Long memberId = 42L;
        var card = MyRoommateCardDto.Response.builder().id(7L).chatRoomId(12L).score(85).build();
        LocalDate start = LocalDate.of(2026, 12, 27);
        List<CalendarDay> days = start.datesUntil(start.plusWeeks(2))
                .map(date -> new CalendarDay(date, false, List.of()))
                .toList();
        when(myRoomMateService.findMyRoommate(memberId)).thenReturn(card);
        when(myRoomMateService.findUpcomingCalendarList(memberId))
                .thenReturn(new MyRoommateUpcomingCalendarListDto.Response(List.of()));
        when(myRoomMateService.findTwoWeekCalendarDays(card.getId())).thenReturn(days);

        var home = homeService.home(memberId);

        assertThat(home.getId()).isEqualTo(card.getId());
        assertThat(home.getChatRoomId()).isEqualTo(card.getChatRoomId());
        assertThat(home.getScore()).isEqualTo(card.getScore());
        assertThat(home.getUpComings()).isEmpty();
        assertThat(home.getCalendarDays()).isEqualTo(days);
    }
}
