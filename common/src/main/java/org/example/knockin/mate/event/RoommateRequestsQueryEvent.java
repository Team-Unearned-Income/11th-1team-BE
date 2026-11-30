package org.example.knockin.mate.event;

import java.util.List;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.mate.dto.RoommateRequestDto.RoommateMatchingRequiredInfo;

@Getter
public class RoommateRequestsQueryEvent extends SynchronousQueryEvent<List<RoommateMatchingRequiredInfo>> {
    private final Long chatRoomId;

    public RoommateRequestsQueryEvent(Long chatRoomId) {
        this.chatRoomId = chatRoomId;
    }
}
