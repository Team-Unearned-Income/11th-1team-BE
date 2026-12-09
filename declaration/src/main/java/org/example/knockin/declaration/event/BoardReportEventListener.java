package org.example.knockin.declaration.event;

import static org.example.knockin.declaration.entity.QRoommateBoardDeclaration.roommateBoardDeclaration;

import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.service.DeclarationService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class BoardReportEventListener {
    private final DeclarationService declarationService;
    private final JPAQueryFactory queryFactory;

    @EventListener
    public void handle(BoardReportRequestedEvent event) {
        declarationService.reportBoard(event.getBoardId(), event.getMemberId(), event.getReason());
        event.complete(true);
    }

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(BoardReportsDeleteEvent event) {
        if (!event.getBoardIds().isEmpty()) {
            queryFactory.delete(roommateBoardDeclaration).where(roommateBoardDeclaration.roommateBoardId.in(event.getBoardIds())).execute();
        }
        event.complete(true);
    }
}
