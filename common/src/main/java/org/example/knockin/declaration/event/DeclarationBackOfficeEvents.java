package org.example.knockin.declaration.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.dto.BoReportDoneListDto;
import org.example.knockin.declaration.dto.BoReportHiddenDto;
import org.example.knockin.declaration.dto.BoReportNoActionDto;
import org.example.knockin.declaration.dto.BoReportSuspendedDto;
import org.example.knockin.declaration.dto.BoReportWaitListDto;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.springframework.data.domain.Pageable;

public final class DeclarationBackOfficeEvents {
    private DeclarationBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class CountMemberReports extends SynchronousQueryEvent<Integer> {
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindReportWaitList extends SynchronousQueryEvent<BoReportWaitListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindReportDoneList extends SynchronousQueryEvent<BoReportDoneListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ReportHidden extends SynchronousQueryEvent<BoReportHiddenDto.Response> {
        private final BoReportHiddenDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ReportNoAction extends SynchronousQueryEvent<BoReportNoActionDto.Response> {
        private final BoReportNoActionDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ReportSuspended extends SynchronousQueryEvent<BoReportSuspendedDto.Response> {
        private final BoReportSuspendedDto.Request request;
    }
}
