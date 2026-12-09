package org.example.knockin.life.event;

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
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class MatchingPreferencesQueryEventListener {
    private final PreferenceConditionServiceImpl preferenceConditionService;
    private final PreferenceConditionRepository preferenceConditionRepository;
    private final PreferenceConditionWeightRepository preferenceConditionWeightRepository;
    private final PreferenceConditionLogRepository preferenceConditionLogRepository;
    private final PreferenceConditionWeightLogRepository preferenceConditionWeightLogRepository;

    @EventListener
    @Transactional(readOnly = true)
    public void handle(MatchingPreferencesQueryEvent.ForScore event) {
        event.complete(new MatchingPreferencesQueryEvent.Details(
                preferenceConditionRepository.findByMemberId(event.getMemberId()).stream()
                        .filter(row -> row.getLifePatternInformation() != null)
                        .map(row -> toConditionRow(row.getMemberId(), row.getId(), row.getLifePatternInformation())).toList(),
                preferenceConditionWeightRepository.findAllByMemberId(event.getMemberId()).stream()
                        .map(row -> toWeightRow(row.getMemberId(), row.getId(), row.getLifePattern())).toList()));
    }

    @EventListener
    @Transactional(readOnly = true)
    public void handle(MatchingPreferencesQueryEvent.Snapshot event) {
        List<Long> informationIds = preferenceConditionRepository.findLifeInformationIdByMemberId(event.getMemberId());
        List<MatchingPreferenceConditionRow> conditions = informationIds.isEmpty() ? List.of()
                : preferenceConditionLogRepository.findLatestLogsWithFetchByMemberId(event.getMemberId(), informationIds).stream()
                        .map(row -> toConditionRow(row.getMemberId(), row.getId(), row.getLifePatternInformation())).toList();
        event.complete(new MatchingPreferencesQueryEvent.Details(conditions,
                preferenceConditionWeightLogRepository.findLatestLogsWithFetchByMemberId(event.getMemberId()).stream()
                        .map(row -> toWeightRow(row.getMemberId(), row.getId(), row.getLifePattern())).toList()));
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

    @EventListener
    public void handle(MatchingPreferencesQueryEvent event) {
        event.complete(new MatchingPreferencesQueryEvent.Details(
                preferenceConditionService.findRowByMemberIdsIn(event.getMemberIds()),
                preferenceConditionService.findWeightRowByMemberIdsIn(event.getMemberIds())));
    }
}
