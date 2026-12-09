package org.example.knockin.util.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.AuthErrorCode;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.EtcErrorCode;
import org.example.knockin.life.event.MatchingLifestylesQueryEvent;
import org.example.knockin.life.event.MatchingPreferencesQueryEvent;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;
import org.springframework.context.ApplicationEventPublisher;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.util.dto.Compatibility;
import org.example.knockin.util.service.LifePatternTypeScoreCalc;
import org.example.knockin.util.service.RoommateScoreService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class JavaRoommateScoreV2Service implements RoommateScoreService {
    private final ApplicationEventPublisher eventPublisher;
    private final List<LifePatternTypeScoreCalc> lifePatternTypeScoreCalcList;
    private final MemberRepository memberRepository;

    private static final Long TOTAL_POINT = 100L;
    private static final Integer NON_PREFERENCE_WEIGHT = 1;
    private static final Integer PREFERENCE_WEIGHT = 2;

    @Override
    public Map<Long, Compatibility> calculateScores(Long requesterId, List<Long> targetMemberIds) {
        if (requesterId == null || targetMemberIds == null || targetMemberIds.isEmpty()) return Map.of();

        Map<Long, Compatibility> resultArray = new HashMap<>();
        memberRepository.findById(requesterId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        MatchingPreferencesQueryEvent.Details preferences = new MatchingPreferencesQueryEvent.ForScore(requesterId).publish(eventPublisher);
        List<MatchingLifestyleRow> myPreferenceList = preferences.conditions().stream()
                .map(row -> new MatchingLifestyleRow(row.memberId(), row.conditionId(), row.lifePatternId(),
                        row.lifePatternInformationId(), row.name(), row.value(), row.description(), row.type(), row.imageUrl()))
                .toList();
        List<MatchingLifestyleRow> myDefaultList = new MatchingLifestylesQueryEvent.ForScore(List.of(requesterId)).publish(eventPublisher);
        List<MatchingLifestyleRow> myFinalLifePatternInformationList = Stream.concat(myPreferenceList.stream(), myDefaultList.stream())
                .filter(item -> item.lifePatternId() != null)
                .collect(Collectors.toMap(MatchingLifestyleRow::lifePatternId, item -> item,
                        (preferenceVal, defaultVal) -> preferenceVal)).values().stream().toList();
        List<MatchingPreferenceConditionWeightRow> preferenceConditionWeightList = preferences.weights();

        List<Member> targetList = memberRepository.findAllById(targetMemberIds);
        Map<Long, List<MatchingLifestyleRow>> targetDefaultPatternMapById =
                new MatchingLifestylesQueryEvent.ForScore(targetList.stream().map(Member::getId).toList()).publish(eventPublisher).stream()
                        .collect(Collectors.groupingBy(MatchingLifestyleRow::memberId));

        for(Member target : targetList) {
            List<MatchingLifestyleRow> targetLifePatternInformation = targetDefaultPatternMapById.getOrDefault(target.getId(), List.of());
            Compatibility compatibility = calculateScores(myFinalLifePatternInformationList, targetLifePatternInformation, preferenceConditionWeightList);
            resultArray.put(target.getId(), compatibility);
        }

        return resultArray;
    }

    @Override
    public Map<Long, Integer> calculateSimpleScores(Long requesterId, List<Long> targetMemberIds) {
        return calculateScores(requesterId, targetMemberIds).entrySet().stream().filter(entry -> entry.getValue() != null)
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getTotalScore()));
    }

    @Override
    public Compatibility calculateScore(Long requesterId, Long targetMemberId) {
        if (targetMemberId == null) return null;
        return calculateScores(requesterId, List.of(targetMemberId)).get(targetMemberId);
    }

    @Override
    public Integer calculateSimpleScore(Long requesterId, Long targetMemberId) {
        Compatibility compatibility = calculateScore(requesterId, targetMemberId);
        return compatibility == null ? null : compatibility.getTotalScore();
    }

    public Compatibility calculateScores(List<MatchingLifestyleRow> me, List<MatchingLifestyleRow> target, List<MatchingPreferenceConditionWeightRow> preferenceConditionWeightList) {
        Map<Long, MatchingLifestyleRow> targetMapByPatternId =
                target.stream().collect(Collectors.toMap(MatchingLifestyleRow::lifePatternId, item -> item, (first, ignored) -> first));
        int lifePatternMaxSize = Math.max(me.size(), target.size());
        double lifePatternPartPoint = (double) TOTAL_POINT / (lifePatternMaxSize + preferenceConditionWeightList.size());
        List<Compatibility.LifeStyleInfo> lifeStyleInfoList = new ArrayList<>();
        double totalScore = 0;

        for(MatchingLifestyleRow myInfo : me) {
            Long patternId = myInfo.lifePatternId();
            MatchingLifestyleRow targetInfo = targetMapByPatternId.get(patternId);

            if (targetInfo != null) {
                Compatibility.LifeStyleInfo lifeStyleInfo = calculateScores(myInfo, targetInfo);
                lifeStyleInfoList.add(lifeStyleInfo);
                int preferenceWeight = preferenceConditionWeightList.stream().anyMatch(weight -> Objects.equals(weight.lifePatternId(), patternId)) ? PREFERENCE_WEIGHT : NON_PREFERENCE_WEIGHT;
                totalScore += ((lifePatternPartPoint * preferenceWeight) * ((double) lifeStyleInfo.getPercent() / TOTAL_POINT));
            } else {
                lifeStyleInfoList.add(Compatibility.LifeStyleInfo.builder().id(patternId).name(myInfo.name()).percent(0).build());
            }
        }

        return Compatibility.builder().totalScore((int) Math.round(totalScore)).lifeStyleInfo(lifeStyleInfoList).build();
    }

    public Compatibility.LifeStyleInfo calculateScores(MatchingLifestyleRow me, MatchingLifestyleRow target) {
        if(!Objects.equals(me.lifePatternId(), target.lifePatternId())) throw new BusinessException(EtcErrorCode.SCORE_CALC_ERROR);

        Integer similarity = lifePatternTypeScoreCalcList.stream()
                .filter(item -> item.supports() == me.type()).findFirst()
                .map(calc -> calc.calculateSimilarity(me, target))
                .orElseThrow(() -> new BusinessException(EtcErrorCode.SCORE_CALC_ERROR));

        return Compatibility.LifeStyleInfo.builder().id(me.lifePatternId()).name(me.name()).percent(similarity).build();
    }
}
