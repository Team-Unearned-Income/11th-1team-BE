package org.example.knockin.mate.event;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.repository.RoommateMatchingRequiredRepository;
import org.example.knockin.mate.service.impl.RoommateMatchingRequiredServiceImpl;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class MateMemberHardDeleteListener {
    private final RoommateMatchingRequiredRepository roommateMatchingRequiredRepository;
    private final RoommateMatchingRequiredServiceImpl roommateMatchingRequiredService;

    @EventListener
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public void handle(RoommateDeletionIdsQueryEvent event) {
        List<Long> matchingRequestIds = roommateMatchingRequiredRepository
                .findMatchingRequestIdsForMembers(event.getMemberIds(), event.getChatRoomIds());
        List<Long> calendarIds = roommateMatchingRequiredRepository
                .findCalendarIdsForMembers(event.getMemberIds(), matchingRequestIds);
        event.complete(matchingRequestIds, calendarIds);
    }

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.Roommates event) {
        roommateMatchingRequiredService.deleteForMembers(event.getMemberIds(), event.getChatRoomIds(), event.getChatScoreIds());
        event.complete();
    }
}
