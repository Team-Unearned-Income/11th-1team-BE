package org.example.knockin.mate.event;

import static org.example.knockin.mate.entity.QMyRoommate.myRoommate;
import static org.example.knockin.mate.entity.QRoommateMatchingRequired.roommateMatchingRequired;

import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.entity.QRoommateMatchingRequired;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.repository.MyRoommateRepository;
import org.example.knockin.mate.service.impl.RoommateMatchingRequiredServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ChatRoommateEventListener {
    private final MyRoommateRepository myRoommateRepository;
    private final RoommateMatchingRequiredServiceImpl matchingRequiredService;
    private final JPAQueryFactory queryFactory;

    @EventListener
    public void handle(MemberHasRoommateQueryEvent event) {
        event.complete(myRoommateRepository.findWithRequiredByMemberId(event.getMemberId()).isPresent());
    }

    @EventListener
    public void handle(RoommateRequestsQueryEvent event) {
        event.complete(List.copyOf(matchingRequiredService.findRequiredDto(event.getChatRoomId())));
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(CancelPendingRoommateRequestEvent event) {
        matchingRequiredService.findLatest(event.getChatRoomId())
                .filter(RoommateMatchingRequired::isPending).ifPresent(RoommateMatchingRequired::cancel);
        event.complete(true);
    }

    @EventListener
    public void handle(ChatRoommateStatusesQueryEvent event) {
        if (event.getChatRoomIds().isEmpty()) {
            event.complete(Map.of());
            return;
        }
        QRoommateMatchingRequired latest = new QRoommateMatchingRequired("latestChatRoommateRequest");
        List<RoommateMatchingRequired> requests = queryFactory.selectFrom(roommateMatchingRequired)
                .where(roommateMatchingRequired.chattingRoomId.in(event.getChatRoomIds()),
                        roommateMatchingRequired.id.eq(JPAExpressions.select(latest.id.max()).from(latest)
                                .where(latest.chattingRoomId.eq(roommateMatchingRequired.chattingRoomId)))).fetch();
        Set<Long> activeRooms = new HashSet<>(queryFactory.select(myRoommate.roommateMatchingRequired.chattingRoomId)
                .from(myRoommate).where(myRoommate.isDeleted.isFalse(),
                        myRoommate.roommateMatchingRequired.chattingRoomId.in(event.getChatRoomIds())).fetch());
        event.complete(requests.stream().collect(Collectors.toMap(RoommateMatchingRequired::getChattingRoomId,
                request -> new ChatRoommateStatusesQueryEvent.Status(request.getStatus(), activeRooms.contains(request.getChattingRoomId())))));
    }
}
