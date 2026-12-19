package org.example.knockin.chat.repository.row;

import java.time.LocalDateTime;
import org.example.knockin.chat.dto.MessageType;

public record ChatMessageRow(Long messageId, Long memberId, String contents,
        LocalDateTime createdAt, MessageType type, Long fileId) {
}
