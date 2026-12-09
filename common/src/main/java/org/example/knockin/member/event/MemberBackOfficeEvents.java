package org.example.knockin.member.event;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.dto.BoMemberAuthDto;
import org.example.knockin.member.dto.BoMemberCancelDto;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.dto.BoMemberUnCancelDto;
import org.springframework.data.domain.Pageable;

public final class MemberBackOfficeEvents {
    private MemberBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class FindMemberList extends SynchronousQueryEvent<BoMemberListDto.Response> {
        private final Pageable pageable;
        private final BoMemberListDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindMember extends SynchronousQueryEvent<Optional<BoMemberDetailDto.Response>> {
        private final Long id;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteMember extends SynchronousQueryEvent<BoMemberCancelDto.Response> {
        private final Long id;
        private final BoMemberCancelDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class UnDeleteMember extends SynchronousQueryEvent<BoMemberUnCancelDto.Response> {
        private final Long id;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class AuthMember extends SynchronousQueryEvent<BoMemberAuthDto.Response> {
        private final Long id;
        private final BoMemberAuthDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class RequireMember extends SynchronousQueryEvent<Long> {
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class SuspendReportedMember extends SynchronousQueryEvent<Boolean> {
        private final Long memberId;
        private final String reason;
    }
}
