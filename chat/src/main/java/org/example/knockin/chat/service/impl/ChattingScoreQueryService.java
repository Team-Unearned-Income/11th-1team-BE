package org.example.knockin.chat.service.impl;

import org.example.knockin.chat.dto.ChattingScoreDto;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.entity.ChattingScore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChattingScoreQueryService {
    private final ChattingScoreServiceImpl chattingScoreService;

    @Transactional(readOnly = true)
    public Optional<ChattingScoreDto> findScore(Long chattingRoomId, Long memberId) {
        return chattingScoreService
                .findByChattingRoomIdAndMemberId(chattingRoomId, memberId)
                .map(score -> new ChattingScoreDto(score.getId(), score.getScore()));
    }

    @Transactional(readOnly = true)
    public List<Long> findScoreIds(Long chattingRoomId) {
        return chattingScoreService.findByChattingRoomId(chattingRoomId).stream()
                .map(ChattingScore::getId)
                .toList();
    }
}
