package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.PreferenceConditionServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MatchingPreferencesQueryEventListener {
    private final PreferenceConditionServiceImpl preferenceConditionService;

    @EventListener
    public void handle(MatchingPreferencesQueryEvent event) {
        event.complete(new MatchingPreferencesQueryEvent.Details(
                preferenceConditionService.findRowByMemberIdsIn(event.getMemberIds()),
                preferenceConditionService.findWeightRowByMemberIdsIn(event.getMemberIds())));
    }
}
