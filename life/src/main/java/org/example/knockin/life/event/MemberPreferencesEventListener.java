package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.PreferenceUpdateService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberPreferencesEventListener {
    private final PreferenceUpdateService service;

    @EventListener
    public void handle(MemberPreferencesEvent.SaveLifestyle event) {
        event.complete(service.saveLifestyle(event.getMemberId(), event.getLifestyleIds()));
    }

    @EventListener
    public void handle(MemberPreferencesEvent.SaveLifestyleLog event) {
        event.complete(service.saveLifestyleLog(event.getMemberId(), event.getLifestyleIds()));
    }

    @EventListener
    public void handle(MemberPreferencesEvent.SaveConditions event) {
        event.complete(service.saveConditions(event.getMemberId(), event.getConditionIds()));
    }

    @EventListener
    public void handle(MemberPreferencesEvent.SaveConditionsLog event) {
        event.complete(service.saveConditionsLog(event.getMemberId(), event.getConditionIds()));
    }

    @EventListener
    public void handle(MemberPreferencesEvent.ModifyLifestyle event) {
        event.complete(service.modifyLifestyle(event.getMemberId(), event.getRequest()));
    }

    @EventListener
    public void handle(MemberPreferencesEvent.ModifyConditions event) {
        event.complete(service.modifyConditions(event.getMemberId(), event.getConditionIds()));
    }
}
