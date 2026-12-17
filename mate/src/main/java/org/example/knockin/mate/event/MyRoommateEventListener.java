package org.example.knockin.mate.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.service.impl.MyRoomMateServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MyRoommateEventListener {

    private final MyRoomMateServiceImpl myRoomMateService;

    @EventListener
    public void handle(MyRoommateInfoEvent event) {
        event.complete(myRoomMateService.findMyRoommate(event.getMemberId()));
    }

    @EventListener
    public void handle(UpcomingCalendarListEvent event) {
        event.complete(myRoomMateService.findUpcomingCalendarList(event.getMemberId()));
    }

    @EventListener
    public void handle(TwoWeekCalendarDaysQueryEvent event) {
        event.complete(myRoomMateService.findTwoWeekCalendarDays(event.getMyRoommateId()));
    }
}
