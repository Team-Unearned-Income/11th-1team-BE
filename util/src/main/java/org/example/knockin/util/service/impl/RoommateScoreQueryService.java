package org.example.knockin.util.service.impl;

import org.springframework.beans.factory.annotation.Qualifier;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.knockin.util.dto.Compatibility;
import org.example.knockin.util.service.RoommateScoreService;
import org.springframework.stereotype.Service;

@Service
public class RoommateScoreQueryService {
    private final RoommateScoreService roommateScoreService;

    public RoommateScoreQueryService(@Qualifier("javaRoommateScoreV2Service") RoommateScoreService roommateScoreService) {
        this.roommateScoreService = roommateScoreService;
    }

    public Map<Long, Compatibility> findCompatibilities(Long memberId, List<Long> opponentIds) {
        Map<Long, Compatibility> scores =
                roommateScoreService.calculateScores(memberId, opponentIds);
        return scores == null ? Map.of() : Collections.unmodifiableMap(new HashMap<>(scores));
    }

    public Optional<Compatibility> findCompatibility(Long memberId, Long opponentId) {
        return Optional.ofNullable(roommateScoreService.calculateScore(memberId, opponentId));
    }

    public Map<Long, Integer> findSimpleScores(Long memberId, List<Long> opponentIds) {
        return Map.copyOf(roommateScoreService.calculateSimpleScores(memberId, opponentIds));
    }

    public Integer findSimpleScore(Long memberId, Long opponentId) {
        return roommateScoreService.calculateSimpleScore(memberId, opponentId);
    }

    public int findTotalScore(Long memberId, Long opponentId) {
        return roommateScoreService.calculateScore(memberId, opponentId).getTotalScore();
    }
}
