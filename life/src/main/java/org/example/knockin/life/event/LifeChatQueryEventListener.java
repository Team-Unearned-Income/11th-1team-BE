package org.example.knockin.life.event;

import static org.example.knockin.life.entity.QMemberLifePatternLog.memberLifePatternLog;

import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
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
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class LifeChatQueryEventListener {
    private final MemberLifePatternService memberLifePatternService;
    private final MemberLifePatternLogRepository memberLifePatternLogRepository;
    private final PreferenceConditionLogRepository preferenceConditionLogRepository;
    private final PreferenceConditionWeightLogRepository preferenceConditionWeightLogRepository;
    private final JPAQueryFactory queryFactory;
    private final MemberLifePatternRepository memberLifePatternRepository;
    private final LifePatternInformationRepository lifePatternInformationRepository;

    @EventListener
    @Transactional(readOnly = true)
    public void handle(MatchingLifestylesQueryEvent.ForScore event) {
        event.complete(memberLifePatternRepository.findAllByMemberIdIn(event.getMemberIds()).stream()
                .filter(row -> row.getMemberId() != null && row.getLifePatternInformation() != null)
                .map(row -> toLifestyleRow(row.getMemberId(), row.getId(), row.getLifePatternInformation()))
                .toList());
    }

    @EventListener
    @Transactional(readOnly = true)
    public void handle(MatchingLifestylesQueryEvent.Snapshot event) {
        List<MemberLifePatternLog> logs = memberLifePatternLogRepository.findLatestLogsWithFetchByMemberId(event.getMemberId());
        if (event.isRequireDegree() && (logs.isEmpty() || logs.getFirst().getMemberLifePatternLogDegree() == null)) {
            throw new BusinessException(LifePatternErrorCode.DEGREE_NOT_FOUND);
        }
        event.complete(logs.stream()
                .map(row -> toLifestyleRow(row.getMemberId(), row.getId(), row.getLifePatternInformation()))
                .toList());
    }

    @EventListener
    @Transactional(readOnly = true)
    public void handle(LifePatternInformationValuesQueryEvent event) {
        event.complete(List.copyOf(lifePatternInformationRepository.findAllValueRowsByLifePatternIdIn(event.getLifePatternIds())));
    }

    private MatchingLifestyleRow toLifestyleRow(Long memberId, Long rowId, LifePatternInformation information) {
        LifePattern pattern = information == null ? null : information.getLifePattern();
        return new MatchingLifestyleRow(memberId, rowId, pattern == null ? null : pattern.getId(),
                information == null ? null : information.getId(), pattern == null ? null : pattern.getName(),
                information == null ? null : information.getDvalue(), information == null ? null : information.getDescription(),
                pattern == null ? null : pattern.getDtype(), null);
    }

    @EventListener
    public void handle(MatchingLifestylesQueryEvent event) {
        event.complete(List.copyOf(memberLifePatternService.findMatchingRowByMemberIdsIn(event.getMemberIds())));
    }

    @EventListener
    public void handle(LatestLifeLogDegreesQueryEvent event) {
        List<MemberLifePatternLog> lifestyle = memberLifePatternLogRepository.findLatestLogsWithFetchByMemberId(event.getMemberId());
        List<PreferenceConditionLog> preference = preferenceConditionLogRepository.findLatestLogsWithFetchByMemberId(event.getMemberId());
        List<PreferenceConditionWeightLog> weight = preferenceConditionWeightLogRepository.findLatestLogsWithFetchByMemberId(event.getMemberId());
        event.complete(new LatestLifeLogDegreesQueryEvent.Degrees(
                lifestyle.isEmpty() || lifestyle.getFirst().getMemberLifePatternLogDegree() == null
                        ? null : lifestyle.getFirst().getMemberLifePatternLogDegree().getId(),
                preference.isEmpty() || preference.getFirst().getPreferenceConditionLogDegree() == null
                        ? null : preference.getFirst().getPreferenceConditionLogDegree().getId(),
                weight.isEmpty() || weight.getFirst().getPreferenceConditionWeightLogDegree() == null
                        ? null : weight.getFirst().getPreferenceConditionWeightLogDegree().getId()));
    }

    @EventListener
    public void handle(MemberLifeLogDegreeIdsQueryEvent event) {
        event.complete(queryFactory.select(memberLifePatternLog.memberLifePatternLogDegree.id).distinct()
                .from(memberLifePatternLog).where(memberLifePatternLog.memberId.eq(event.getMemberId())).fetch());
    }
}
