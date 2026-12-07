package org.example.knockin.alarm.event;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.Notification;
import org.example.knockin.alarm.service.impl.NotificationServiceImpl;
import org.example.knockin.meta.dto.BoNoticeDto;
import org.example.knockin.meta.dto.BoNoticeListDto;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NoticeBackOfficeEventListener {
    private final NotificationServiceImpl notificationService;

    @EventListener
    public void handle(NoticeBackOfficeEvents.SaveNotice event) {
        BoNoticeDto.Request request = event.getRequest();
        notificationService.saveNotification(Notification.builder()
                .memberId(event.getMemberId())
                .title(request.getTitle())
                .contents(request.getContents())
                .build());
        event.complete(BoNoticeDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(NoticeBackOfficeEvents.FindNoticeList event) {
        event.complete(BoNoticeListDto.Response.builder()
                .notices(notificationService.findBoNotificationList(event.getPageable())).build());
    }

    @EventListener
    public void handle(NoticeBackOfficeEvents.FindNotice event) {
        event.complete(notificationService.findBoNotification(event.getId()));
    }

    @EventListener
    public void handle(NoticeBackOfficeEvents.ModifyNotice event) {
        Notification notification = notificationService.findNotificationById(event.getId());
        notification.modifyNotification(event.getRequest(), event.getMemberId());
        event.complete(BoNoticeDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(NoticeBackOfficeEvents.DeleteNotice event) {
        Notification notification = notificationService.findNotificationById(event.getId());
        notification.deleteNotification(event.getMemberId());
        event.complete(BoNoticeDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }
}
