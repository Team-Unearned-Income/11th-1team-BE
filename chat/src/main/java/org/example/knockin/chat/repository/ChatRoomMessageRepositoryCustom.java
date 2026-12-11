package org.example.knockin.chat.repository;

import java.util.List;
import org.example.knockin.chat.repository.row.ChatMessageRow;
import org.example.knockin.chat.repository.row.ChatRoomUnreadCountRow;

public interface ChatRoomMessageRepositoryCustom {
    List<ChatMessageRow> findMessageRows(Long chatRoomId);

    List<ChatRoomUnreadCountRow> findUnreadMessageCounts(Long memberId, List<Long> chatRoomIds);

    long markUnreadMessagesAsRead(Long chatRoomId, Long memberId);
}
