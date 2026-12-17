package org.example.knockin.mate.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.mate.dto.MyRoommateCardDto;

@Getter
@RequiredArgsConstructor
public class MyRoommateInfoEvent extends SynchronousQueryEvent<MyRoommateCardDto.Response> {
    private final Long memberId;
}
