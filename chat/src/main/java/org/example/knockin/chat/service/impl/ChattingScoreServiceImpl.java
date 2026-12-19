package org.example.knockin.chat.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.entity.ChattingRequired;
import org.example.knockin.chat.entity.ChattingScore;
import org.example.knockin.chat.repository.ChattingScoreRepository;
import org.example.knockin.life.event.LatestLifeLogDegreesQueryEvent;
import org.example.knockin.life.event.MemberLifeLogDegreeIdsQueryEvent;
import org.example.knockin.util.event.RoommateScoreQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChattingScoreServiceImpl {

    private final ChattingScoreRepository chattingScoreRepository;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public List<ChattingScore> createAndSaveScores(ChattingRequired chattingRequired) {
        Long requesterId = chattingRequired.getRequesterId();
        Long requesteeId = chattingRequired.getRequesteeId();

        ChattingScore requesterChattingScore = createChattingScore(requesterId, requesteeId, chattingRequired);
        ChattingScore requesteeChattingScore = createChattingScore(requesteeId, requesterId, chattingRequired);

        return chattingScoreRepository.saveAll(List.of(requesterChattingScore, requesteeChattingScore));
    }

    private ChattingScore createChattingScore(Long requesterId, Long requesteeId, ChattingRequired chattingRequired) {
        int score = new RoommateScoreQueryEvent(requesterId, requesteeId).publish(publisher);
        LatestLifeLogDegreesQueryEvent.Degrees degrees = new LatestLifeLogDegreesQueryEvent(requesterId).publish(publisher);
        return ChattingScore.builder().chattingRequired(chattingRequired)
                .memberLifePatternLogDegreeId(degrees.lifestyle())
                .preferenceConditionLogDegreeId(degrees.preference())
                .preferenceConditionWeightLogDegreeId(degrees.weight())
                .score(score).build();
    }

    @Transactional(readOnly = true)
    public Optional<ChattingScore> findByChattingRoomIdAndMemberId(Long chattingRoomId, Long memberId) {
        List<Long> degreeIds = new MemberLifeLogDegreeIdsQueryEvent(memberId).publish(publisher);
        return chattingScoreRepository.findByChattingRoomIdAndDegreeIds(chattingRoomId, degreeIds);
    }

    public Optional<ChattingScore> findById(Long id) {
        return id == null ? Optional.empty() : chattingScoreRepository.findById(id);
    }

    public List<ChattingScore> findByChattingRoomId(Long chattingRoomId) {
        return chattingScoreRepository.findByChattingRoomId(chattingRoomId);
    }

    public List<ChattingScore> saveAll(List<ChattingScore> chattingScores) {
        return chattingScoreRepository.saveAll(chattingScores);
    }

    @Transactional(readOnly = true)
    public Optional<ChattingScore> findByChattingRequiredIdAndMemberId(Long chattingRequiredId, Long memberId) {
        List<Long> degreeIds = new MemberLifeLogDegreeIdsQueryEvent(memberId).publish(publisher);
        return chattingScoreRepository.findOneByChattingRequiredIdAndDegreeIds(chattingRequiredId, degreeIds);
    }

    public List<ChattingScore> findByChattingRequiredId(Long chattingRequiredId) {
        return chattingScoreRepository.findByChattingRequiredId(chattingRequiredId);
    }
}
