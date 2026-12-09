package org.example.knockin.mate.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.service.RoommateMatchingService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoommateMatchingEventListener {
    private final RoommateMatchingService roommateMatchingService;

    @EventListener
    public void handle(RoommateMatchingListQueryEvent event) {
        event.complete(roommateMatchingService.findMatchingList(event.getMemberId(), event.getRequest()));
    }

    @EventListener
    public void handle(RoommateMatchingDetailQueryEvent event) {
        event.complete(roommateMatchingService.findMatchingDetail(event.getTargetMemberId(), event.getRequesterId()));
    }

    @EventListener
    public void handle(RoommateMatchingLikeEvent event) {
        event.complete(roommateMatchingService.likeMatching(event.getSenderId(), event.getReceiverId()));
    }

    @EventListener
    public void handle(RoommateMatchingReportEvent event) {
        event.complete(roommateMatchingService.reportMatching(event.getReporterId(), event.getReportedId(), event.getRequest()));
    }
}
