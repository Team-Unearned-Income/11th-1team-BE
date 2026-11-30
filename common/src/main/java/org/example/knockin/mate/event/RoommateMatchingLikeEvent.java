package org.example.knockin.mate.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.util.dto.MatchDto;

@Getter
@RequiredArgsConstructor
public class RoommateMatchingLikeEvent extends SynchronousQueryEvent<MatchDto.Response> {
    private final Long senderId;
    private final Long receiverId;
}
