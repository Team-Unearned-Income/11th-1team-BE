package org.example.knockin.life.service.impl;

import org.example.knockin.life.event.LatestLifeLogDegreesQueryEvent;
import org.example.knockin.life.event.LifePatternInformationValuesQueryEvent;
import org.example.knockin.life.event.MatchingLifestylesQueryEvent;
import org.example.knockin.life.event.MemberLifeLogDegreeIdsQueryEvent;

import java.util.List;
import org.example.knockin.life.repository.row.LifePatternInformationValueRow;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.LifePatternErrorCode;
import org.example.knockin.life.entity.LifePattern;
import org.example.knockin.life.entity.LifePatternInformation;
import org.example.knockin.life.entity.MemberLifePatternLog;
import org.example.knockin.life.entity.PreferenceConditionLog;
import org.example.knockin.life.entity.PreferenceConditionWeightLog;
import org.example.knockin.life.repository.MemberLifePatternLogRepository;
import org.example.knockin.life.repository.MemberLifePatternRepository;
import org.example.knockin.life.repository.LifePatternInformationRepository;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.repository.PreferenceConditionLogRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightLogRepository;
import org.example.knockin.life.service.impl.MemberLifePatternService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class LifeChatQueryService {
    private final MemberLifePatternService memberLifePatternService;
    private final MemberLifePatternLogRepository memberLifePatternLogRepository;
    private final PreferenceConditionLogRepository preferenceConditionLogRepository;
    private final PreferenceConditionWeightLogRepository preferenceConditionWeightLogRepository;
    private final MemberLifePatternRepository memberLifePatternRepository;
    private final LifePatternInformationRepository lifePatternInformationRepository;

    @Transactional(readOnly = true)
    public List<MatchingLifestyleRow> findForScore(List<Long> memberIds) {
        return memberLifePatternRepository.findAllByMemberIdIn(memberIds).stream()
                .filter(row -> row.getMemberId() != null && row.getLifePatternInformation() != null)
                .map(row -> toLifestyleRow(row.getMemberId(), row.getId(), row.getLifePatternInformation()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MatchingLifestyleRow> findSnapshot(Long memberId, boolean requireDegree) {
        List<MemberLifePatternLog> logs = memberLifePatternLogRepository.findLatestLogsWithFetchByMemberId(memberId);
        if (requireDegree && (logs.isEmpty() || logs.getFirst().getMemberLifePatternLogDegree() == null)) {
            throw new BusinessException(LifePatternErrorCode.DEGREE_NOT_FOUND);
        }
        return logs.stream()
                .map(row -> toLifestyleRow(row.getMemberId(), row.getId(), row.getLifePatternInformation()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LifePatternInformationValueRow> findInformationValues(List<Long> lifePatternIds) {
        return List.copyOf(lifePatternInformationRepository.findAllValueRowsByLifePatternIdIn(lifePatternIds));
    }

    private MatchingLifestyleRow toLifestyleRow(Long memberId, Long rowId, LifePatternInformation information) {
        LifePattern pattern = information == null ? null : information.getLifePattern();
        return new MatchingLifestyleRow(memberId, rowId, pattern == null ? null : pattern.getId(),
                information == null ? null : information.getId(), pattern == null ? null : pattern.getName(),
                information == null ? null : information.getDvalue(), information == null ? null : information.getDescription(),
                pattern == null ? null : pattern.getDtype(), null);
    }

    public List<MatchingLifestyleRow> findMatchingRows(List<Long> memberIds) {
        return List.copyOf(memberLifePatternService.findMatchingRowByMemberIdsIn(memberIds));
    }

    public LatestLifeLogDegreesQueryEvent.Degrees findLatestDegrees(Long memberId) {
        List<MemberLifePatternLog> lifestyle = memberLifePatternLogRepository.findLatestLogsWithFetchByMemberId(memberId);
        List<PreferenceConditionLog> preference = preferenceConditionLogRepository.findLatestLogsWithFetchByMemberId(memberId);
        List<PreferenceConditionWeightLog> weight = preferenceConditionWeightLogRepository.findLatestLogsWithFetchByMemberId(memberId);
        return new LatestLifeLogDegreesQueryEvent.Degrees(
                lifestyle.isEmpty() || lifestyle.getFirst().getMemberLifePatternLogDegree() == null
                        ? null : lifestyle.getFirst().getMemberLifePatternLogDegree().getId(),
                preference.isEmpty() || preference.getFirst().getPreferenceConditionLogDegree() == null
                        ? null : preference.getFirst().getPreferenceConditionLogDegree().getId(),
                weight.isEmpty() || weight.getFirst().getPreferenceConditionWeightLogDegree() == null
                        ? null : weight.getFirst().getPreferenceConditionWeightLogDegree().getId());
    }

    public List<Long> findDegreeIds(Long memberId) {
        return memberLifePatternLogRepository.findDegreeIdsByMemberId(memberId);
    }
}
