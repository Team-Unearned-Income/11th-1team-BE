package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.service.impl.NotificationServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NoticeBackOfficeEventListener {
    private final NotificationServiceImpl notificationService;

    @EventListener
    public void handle(NoticeBackOfficeEvents.SaveNotice event) {
        event.complete(notificationService.saveNotice(event.getRequest(), event.getMemberId()));
    }

    @EventListener
    public void handle(NoticeBackOfficeEvents.FindNoticeList event) {
        event.complete(notificationService.findNoticeListForBackOffice(event.getPageable()));
    }

    @EventListener
    public void handle(NoticeBackOfficeEvents.FindNotice event) {
        event.complete(notificationService.findBoNotification(event.getId()));
    }

    @EventListener
    public void handle(NoticeBackOfficeEvents.ModifyNotice event) {
        event.complete(notificationService.modifyNotice(event.getId(), event.getRequest(), event.getMemberId()));
    }

    @EventListener
    public void handle(NoticeBackOfficeEvents.DeleteNotice event) {
        event.complete(notificationService.deleteNotice(event.getId(), event.getMemberId()));
    }
}
