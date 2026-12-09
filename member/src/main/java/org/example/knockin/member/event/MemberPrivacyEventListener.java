package org.example.knockin.member.event;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.entity.MemberPrivacy;
import org.example.knockin.member.service.impl.MemberPrivacyServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class MemberPrivacyEventListener {
    private final MemberPrivacyServiceImpl memberPrivacyService;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(MemberPrivacyChangeEvent event) {
        List<MemberPrivacy> privacies = event.getMemberIds().stream()
                .map(id -> memberPrivacyService.findByMemberId(id).getFirst()).toList();
        privacies.forEach(privacy -> privacy.changeState(event.getState()));
        event.complete(true);
    }
}
