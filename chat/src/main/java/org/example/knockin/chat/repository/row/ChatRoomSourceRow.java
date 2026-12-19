package org.example.knockin.chat.repository.row;

import java.time.LocalDateTime;

public record ChatRoomSourceRow(Long chatRoomId, Long opponentMemberId,
        LocalDateTime createdAt, String lastMessage, LocalDateTime lastMessageAt) {
}
