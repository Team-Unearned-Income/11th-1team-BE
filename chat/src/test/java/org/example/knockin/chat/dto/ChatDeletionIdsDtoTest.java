package org.example.knockin.chat.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.example.knockin.chat.event.ChatDeletionIdsQueryEvent;
import org.junit.jupiter.api.Test;

class ChatDeletionIdsDtoTest {
    @Test
    void exposesImmutableSnapshotsThroughTheExistingEventInterface() {
        List<Long> requests = new ArrayList<>(List.of(1L));
        List<Long> rooms = new ArrayList<>(List.of(2L));
        List<Long> scores = new ArrayList<>(List.of(3L));
        ChatDeletionIdsDto dto = new ChatDeletionIdsDto(requests, rooms, scores);
        ChatDeletionIdsQueryEvent event = new ChatDeletionIdsQueryEvent(List.of(10L));
        event.complete(dto);

        requests.clear();
        rooms.clear();
        scores.clear();

        ChatDeletionIdsQueryEvent.Ids result = event.getResult();
        assertThat(result).isSameAs(dto);
        assertThat(result.requestIds()).containsExactly(1L);
        assertThat(result.roomIds()).containsExactly(2L);
        assertThat(result.scoreIds()).containsExactly(3L);
        assertThatThrownBy(() -> result.requestIds().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.roomIds().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.scoreIds().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
}
