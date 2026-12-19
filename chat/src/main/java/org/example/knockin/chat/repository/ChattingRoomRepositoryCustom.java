package org.example.knockin.chat.repository;

import java.util.List;
import org.example.knockin.chat.repository.row.ChatRoomSourceRow;

public interface ChattingRoomRepositoryCustom {
    List<ChatRoomSourceRow> findSourceRowsByMemberId(Long memberId);

    boolean existsActiveRoomBetweenMembers(Long memberAId, Long memberBId);

    long countActiveRoomsByMemberId(Long memberId);
}
