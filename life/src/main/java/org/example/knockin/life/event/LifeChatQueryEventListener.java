package org.example.knockin.life.event;

import static org.example.knockin.life.entity.QMemberLifePatternLog.memberLifePatternLog;

import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.entity.MemberLifePatternLog;
import org.example.knockin.life.entity.PreferenceConditionLog;
import org.example.knockin.life.entity.PreferenceConditionWeightLog;
import org.example.knockin.life.repository.MemberLifePatternLogRepository;
import org.example.knockin.life.repository.PreferenceConditionLogRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightLogRepository;
import org.example.knockin.life.service.impl.MemberLifePatternService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LifeChatQueryEventListener {
    private final MemberLifePatternService memberLifePatternService;
    private final MemberLifePatternLogRepository memberLifePatternLogRepository;
    private final PreferenceConditionLogRepository preferenceConditionLogRepository;
    private final PreferenceConditionWeightLogRepository preferenceConditionWeightLogRepository;
    private final JPAQueryFactory queryFactory;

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
