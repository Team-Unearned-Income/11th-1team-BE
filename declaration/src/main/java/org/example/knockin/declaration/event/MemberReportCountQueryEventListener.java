package org.example.knockin.declaration.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.repository.MemberDeclarationRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberReportCountQueryEventListener {
    private final MemberDeclarationRepository memberDeclarationRepository;

    @EventListener
    public void handle(DeclarationBackOfficeEvents.CountMemberReports event) {
        event.complete(Math.toIntExact(memberDeclarationRepository.countByReportedId(event.getMemberId())));
    }
}
