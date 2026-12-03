package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.PreferenceConditionServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class MemberPreferencesEventListener {
    private final PreferenceConditionServiceImpl preferenceConditionService;

    @EventListener
    public void handle(MemberPreferencesEvent.SaveLifestyle event) {
        preferenceConditionService.deletePreferenceConditionByMemberId(event.getMemberId());
        event.complete(preferenceConditionService.saveAll(event.getMemberId(), event.getLifestyleIds()));
    }

    @EventListener
    public void handle(MemberPreferencesEvent.SaveLifestyleLog event) {
        Long degree = preferenceConditionService.findNextLogDegree(event.getMemberId());
        Long degreeId = preferenceConditionService.saveLogDegree(degree);
        event.complete(preferenceConditionService.saveLogsAll(event.getMemberId(), degreeId, event.getLifestyleIds()));
    }

    @EventListener
    public void handle(MemberPreferencesEvent.SaveConditions event) {
        preferenceConditionService.deletePreferenceConditionWeightByMemberId(event.getMemberId());
        event.complete(preferenceConditionService.savePreferenceConditionWeights(event.getMemberId(), event.getConditionIds()));
    }

    @EventListener
    public void handle(MemberPreferencesEvent.SaveConditionsLog event) {
        Long degree = preferenceConditionService.findNextWeightLogDegreeNumber(event.getMemberId());
        Long degreeId = preferenceConditionService.savePreferenceConditionWeightLogDegree(degree);
        event.complete(preferenceConditionService.savePreferenceConditionWeightLogs(event.getMemberId(), event.getConditionIds(), degreeId));
    }

    @EventListener
    public void handle(MemberPreferencesEvent.ModifyLifestyle event) {
        preferenceConditionService.modifyPreferenceLifeStyle(event.getRequest(), event.getMemberId());
        Long degree = preferenceConditionService.findNextLogDegree(event.getMemberId());
        Long degreeId = preferenceConditionService.saveLogDegree(degree);
        preferenceConditionService.saveLogsAll(event.getMemberId(), degreeId);
        event.complete(true);
    }

    @EventListener
    public void handle(MemberPreferencesEvent.ModifyConditions event) {
        preferenceConditionService.deletePreferenceConditionWeightByMemberId(event.getMemberId());
        preferenceConditionService.savePreferenceConditionWeights(event.getMemberId(), event.getConditionIds());
        Long degree = preferenceConditionService.findNextWeightLogDegreeNumber(event.getMemberId());
        Long degreeId = preferenceConditionService.savePreferenceConditionWeightLogDegree(degree);
        preferenceConditionService.modifyPreferenceConditionWeightLog(event.getMemberId(), degreeId);
        event.complete(true);
    }
}
