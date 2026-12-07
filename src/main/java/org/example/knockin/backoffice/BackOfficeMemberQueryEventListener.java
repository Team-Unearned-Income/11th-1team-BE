package org.example.knockin.backoffice;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BackOfficeMemberQueryEventListener {
    private final BackOfficeMemberQueryRepository repository;
    private final ApplicationEventPublisher publisher;

    @EventListener
    public void handle(MemberBackOfficeEvents.FindMemberList event) {
        event.complete(BoMemberListDto.Response.builder()
                .memberInfoList(repository.findBackOfficeMemberList(event.getPageable(), event.getRequest()))
                .build());
    }

    @EventListener
    public void handle(MemberBackOfficeEvents.FindMember event) {
        Long id = event.getId();
        new MemberBackOfficeEvents.RequireMember(id).publish(publisher);
        event.complete(Optional.ofNullable(repository.findBackOfficeMember(id)));
    }
}
