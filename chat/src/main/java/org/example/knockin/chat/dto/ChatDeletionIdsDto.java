package org.example.knockin.chat.dto;

import java.util.List;
import org.example.knockin.chat.event.ChatDeletionIdsQueryEvent;

public record ChatDeletionIdsDto(
        List<Long> requestIds,
        List<Long> roomIds,
        List<Long> scoreIds
) implements ChatDeletionIdsQueryEvent.Ids {
    public ChatDeletionIdsDto {
        requestIds = List.copyOf(requestIds);
        roomIds = List.copyOf(roomIds);
        scoreIds = List.copyOf(scoreIds);
    }
}
