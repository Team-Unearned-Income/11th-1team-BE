package org.example.knockin.chat.repository;

import java.util.Optional;
import java.util.List;
import org.example.knockin.chat.entity.ChattingScore;

public interface ChattingScoreRepositoryCustom {
    Optional<ChattingScore> findByChattingRoomIdAndDegreeIds(Long chattingRoomId, List<Long> degreeIds);

    List<ChattingScore> findByChattingRoomId(Long chattingRoomId);

    Optional<ChattingScore> findOneByChattingRequiredIdAndDegreeIds(Long chattingRequiredId, List<Long> degreeIds);
}