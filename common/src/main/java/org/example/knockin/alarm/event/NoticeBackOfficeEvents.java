package org.example.knockin.alarm.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.meta.dto.BoNoticeDetailDto;
import org.example.knockin.meta.dto.BoNoticeDto;
import org.example.knockin.meta.dto.BoNoticeListDto;
import org.springframework.data.domain.Pageable;

public final class NoticeBackOfficeEvents {
    private NoticeBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class SaveNotice extends SynchronousQueryEvent<BoNoticeDto.Response> {
        private final BoNoticeDto.Request request;
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindNoticeList extends SynchronousQueryEvent<BoNoticeListDto.Response> {
        private final Pageable pageable;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindNotice extends SynchronousQueryEvent<BoNoticeDetailDto.Response> {
        private final Long id;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class ModifyNotice extends SynchronousQueryEvent<BoNoticeDto.Response> {
        private final BoNoticeDto.Request request;
        private final Long id;
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class DeleteNotice extends SynchronousQueryEvent<BoNoticeDto.Response> {
        private final Long id;
        private final Long memberId;
    }
}
