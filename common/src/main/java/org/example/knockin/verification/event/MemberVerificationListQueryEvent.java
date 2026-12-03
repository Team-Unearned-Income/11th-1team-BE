package org.example.knockin.verification.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.verification.dto.MyVerificationListDto;
import org.springframework.data.domain.Pageable;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
@RequiredArgsConstructor
public class MemberVerificationListQueryEvent extends SynchronousQueryEvent<MyVerificationListDto.Response> {
    private final Pageable pageable;
    private final Long memberId;
}
