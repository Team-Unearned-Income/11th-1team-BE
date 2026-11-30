package org.example.knockin.mate.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.dto.MemberReportDto;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
@RequiredArgsConstructor
public class RoommateMatchingReportEvent extends SynchronousQueryEvent<MemberReportDto.Response> {
    private final Long reporterId;
    private final Long reportedId;
    private final MemberReportDto.Request request;
}
