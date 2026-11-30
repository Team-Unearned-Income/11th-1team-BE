package org.example.knockin.mate.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.util.dto.MatchListDto;
import org.springframework.data.domain.Slice;

@Getter
@RequiredArgsConstructor
public class RoommateMatchingListQueryEvent extends SynchronousQueryEvent<Slice<MatchListDto.Response>> {
    private final Long memberId;
    private final MatchListDto.Request request;
}
