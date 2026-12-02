package org.example.knockin.declaration.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.service.DeclarationService;
import org.example.knockin.member.event.MemberHardDeleteCleanupEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeclarationMemberHardDeleteListener {
    private final DeclarationService declarationService;

    @EventListener
    public void handle(MemberHardDeleteCleanupEvent.Declarations event) {
        declarationService.deleteForMembers(event.getMemberIds());
        event.complete();
    }
}
