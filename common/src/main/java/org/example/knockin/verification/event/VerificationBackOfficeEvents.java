package org.example.knockin.verification.event;

import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.verification.dto.BoVerificationApproveListDto;
import org.example.knockin.verification.dto.BoVerificationCancelListDto;
import org.example.knockin.verification.dto.BoVerificationDto;
import org.example.knockin.verification.dto.BoVerificationWaitingDetailDto;
import org.example.knockin.verification.dto.BoVerificationWaitingListDto;
import org.springframework.data.domain.Pageable;

public final class VerificationBackOfficeEvents {
    private VerificationBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class FindMemberRows extends SynchronousQueryEvent<List<BoMemberListDto.Response.MemberInfo>> {
        private final Pageable pageable;
        private final BoMemberListDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindMemberDetail extends SynchronousQueryEvent<Optional<BoMemberDetailDto.Response>> {
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindVerificationApproves extends SynchronousQueryEvent<BoVerificationApproveListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindVerificationCancels extends SynchronousQueryEvent<BoVerificationCancelListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindVerificationsList extends SynchronousQueryEvent<BoVerificationWaitingListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindVerifications extends SynchronousQueryEvent<BoVerificationWaitingDetailDto.Response> {
        private final Long id;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class SaveVerifications extends SynchronousQueryEvent<BoVerificationDto.Response> {
        private final Long id;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteVerifications extends SynchronousQueryEvent<BoVerificationDto.Response> {
        private final Long id;
        private final String rejectReason;
    }
}
