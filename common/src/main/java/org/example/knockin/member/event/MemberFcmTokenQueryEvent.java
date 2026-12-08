package org.example.knockin.member.event;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
@RequiredArgsConstructor
public final class MemberFcmTokenQueryEvent extends SynchronousQueryEvent<Optional<String>> {
    private final Long memberId;
}
