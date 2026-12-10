package org.example.knockin.life.service.impl;

import org.example.knockin.life.event.MatchingPreferencesQueryEvent;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.example.knockin.life.entity.LifePattern;
import org.example.knockin.life.entity.LifePatternInformation;
import org.example.knockin.life.repository.PreferenceConditionRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightRepository;
import org.example.knockin.life.repository.PreferenceConditionLogRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightLogRepository;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;
import org.example.knockin.life.service.impl.PreferenceConditionServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MatchingPreferencesQueryService {
    private final PreferenceConditionServiceImpl preferenceConditionService;
    private final PreferenceConditionRepository preferenceConditionRepository;
    private final PreferenceConditionWeightRepository preferenceConditionWeightRepository;
    private final PreferenceConditionLogRepository preferenceConditionLogRepository;
    private final PreferenceConditionWeightLogRepository preferenceConditionWeightLogRepository;

    @Transactional(readOnly = true)
    public MatchingPreferencesQueryEvent.Details findForScore(Long memberId) {
        return new MatchingPreferencesQueryEvent.Details(
                preferenceConditionRepository.findByMemberId(memberId).stream()
                        .filter(row -> row.getLifePatternInformation() != null)
                        .map(row -> toConditionRow(row.getMemberId(), row.getId(), row.getLifePatternInformation())).toList(),
                preferenceConditionWeightRepository.findAllByMemberId(memberId).stream()
                        .map(row -> toWeightRow(row.getMemberId(), row.getId(), row.getLifePattern())).toList());
    }

    @Transactional(readOnly = true)
    public MatchingPreferencesQueryEvent.Details findSnapshot(Long memberId) {
        List<Long> informationIds = preferenceConditionRepository.findLifeInformationIdByMemberId(memberId);
        List<MatchingPreferenceConditionRow> conditions = informationIds.isEmpty() ? List.of()
                : preferenceConditionLogRepository.findLatestLogsWithFetchByMemberId(memberId, informationIds).stream()
                        .map(row -> toConditionRow(row.getMemberId(), row.getId(), row.getLifePatternInformation())).toList();
        return new MatchingPreferencesQueryEvent.Details(conditions,
                preferenceConditionWeightLogRepository.findLatestLogsWithFetchByMemberId(memberId).stream()
                        .map(row -> toWeightRow(row.getMemberId(), row.getId(), row.getLifePattern())).toList());
    }

    private MatchingPreferenceConditionRow toConditionRow(Long memberId, Long rowId, LifePatternInformation information) {
        LifePattern pattern = information == null ? null : information.getLifePattern();
        return new MatchingPreferenceConditionRow(memberId, rowId, pattern == null ? null : pattern.getId(),
                information == null ? null : information.getId(), pattern == null ? null : pattern.getName(),
                information == null ? null : information.getDvalue(), information == null ? null : information.getDescription(),
                pattern == null ? null : pattern.getDtype(), null);
    }

    private MatchingPreferenceConditionWeightRow toWeightRow(Long memberId, Long rowId, LifePattern pattern) {
        return new MatchingPreferenceConditionWeightRow(memberId, rowId,
                pattern == null ? null : pattern.getId(), pattern == null ? null : pattern.getName(), null);
    }

    public MatchingPreferencesQueryEvent.Details findByMemberIds(List<Long> memberIds) {
        return new MatchingPreferencesQueryEvent.Details(
                preferenceConditionService.findRowByMemberIdsIn(memberIds),
                preferenceConditionService.findWeightRowByMemberIdsIn(memberIds));
    }
}
