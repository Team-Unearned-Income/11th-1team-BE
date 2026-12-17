package org.example.knockin.util.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.dto.MyRoommateCardDto;
import org.example.knockin.mate.dto.MyRoommateMonthlyCalendarListDto.CalendarDay;
import org.example.knockin.mate.event.MyRoommateInfoEvent;
import org.example.knockin.mate.event.MyRoommateUpcomingCalendarListDto.CalendarItem;
import org.example.knockin.mate.event.TwoWeekCalendarDaysQueryEvent;
import org.example.knockin.mate.event.UpcomingCalendarListEvent;
import org.example.knockin.util.dto.HomeDto;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HomeServiceImpl {

    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public HomeDto.Response home(Long memberId) {
        MyRoommateCardDto.Response roommateCard = new MyRoommateInfoEvent(memberId).publish(eventPublisher);
        List<CalendarItem> upComings = new UpcomingCalendarListEvent(memberId).publish(eventPublisher).getCalendars();
        List<CalendarDay> calendarDays = new TwoWeekCalendarDaysQueryEvent(roommateCard.getId()).publish(eventPublisher);

        return HomeDto.Response.of(roommateCard, calendarDays, upComings);
    }
}
