package org.example.knockin.mate.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.util.dto.MatchDetailDto;

@Getter
@RequiredArgsConstructor
public class RoommateMatchingDetailQueryEvent extends SynchronousQueryEvent<MatchDetailDto.Response> {
    private final Long targetMemberId;
    private final Long requesterId;
}
