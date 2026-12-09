package org.example.knockin.verification.event;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.repository.BackOfficeMemberQueryRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BackOfficeMemberVerificationQueryEventListener {
    private final BackOfficeMemberQueryRepository repository;

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindMemberRows event) {
        event.complete(repository.findBackOfficeMemberList(event.getPageable(), event.getRequest()));
    }

    @EventListener
    public void handle(VerificationBackOfficeEvents.FindMemberDetail event) {
        event.complete(Optional.ofNullable(repository.findBackOfficeMember(event.getMemberId())));
    }
}
