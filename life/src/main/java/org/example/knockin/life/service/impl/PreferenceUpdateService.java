package org.example.knockin.life.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.dto.ModifyPreferencesLifeStyleDto;
import org.example.knockin.life.service.impl.PreferenceConditionServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class PreferenceUpdateService {
    private final PreferenceConditionServiceImpl preferenceConditionService;

    public List<Long> saveLifestyle(Long memberId, List<Long> lifestyleIds) {
        preferenceConditionService.deletePreferenceConditionByMemberId(memberId);
        return preferenceConditionService.saveAll(memberId, lifestyleIds);
    }

    public List<Long> saveLifestyleLog(Long memberId, List<Long> lifestyleIds) {
        Long degree = preferenceConditionService.findNextLogDegree(memberId);
        Long degreeId = preferenceConditionService.saveLogDegree(degree);
        return preferenceConditionService.saveLogsAll(memberId, degreeId, lifestyleIds);
    }

    public List<Long> saveConditions(Long memberId, List<Long> conditionIds) {
        preferenceConditionService.deletePreferenceConditionWeightByMemberId(memberId);
        return preferenceConditionService.savePreferenceConditionWeights(memberId, conditionIds);
    }

    public List<Long> saveConditionsLog(Long memberId, List<Long> conditionIds) {
        Long degree = preferenceConditionService.findNextWeightLogDegreeNumber(memberId);
        Long degreeId = preferenceConditionService.savePreferenceConditionWeightLogDegree(degree);
        return preferenceConditionService.savePreferenceConditionWeightLogs(memberId, conditionIds, degreeId);
    }

    public boolean modifyLifestyle(Long memberId, ModifyPreferencesLifeStyleDto.Request request) {
        preferenceConditionService.modifyPreferenceLifeStyle(request, memberId);
        Long degree = preferenceConditionService.findNextLogDegree(memberId);
        Long degreeId = preferenceConditionService.saveLogDegree(degree);
        preferenceConditionService.saveLogsAll(memberId, degreeId);
        return true;
    }

    public boolean modifyConditions(Long memberId, List<Long> conditionIds) {
        preferenceConditionService.deletePreferenceConditionWeightByMemberId(memberId);
        preferenceConditionService.savePreferenceConditionWeights(memberId, conditionIds);
        Long degree = preferenceConditionService.findNextWeightLogDegreeNumber(memberId);
        Long degreeId = preferenceConditionService.savePreferenceConditionWeightLogDegree(degree);
        preferenceConditionService.modifyPreferenceConditionWeightLog(memberId, degreeId);
        return true;
    }
}
