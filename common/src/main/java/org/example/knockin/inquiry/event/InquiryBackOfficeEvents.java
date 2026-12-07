package org.example.knockin.inquiry.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.inquiry.dto.BoInquiryDetailDto;
import org.example.knockin.inquiry.dto.BoInquiryListDto;
import org.example.knockin.inquiry.dto.BoInquiryReplyDto;
import org.springframework.data.domain.Pageable;

public final class InquiryBackOfficeEvents {
    private InquiryBackOfficeEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class SaveInquiryReply extends SynchronousQueryEvent<BoInquiryReplyDto.Response> {
        private final BoInquiryReplyDto.Request request;
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindInquirieList extends SynchronousQueryEvent<BoInquiryListDto.Response> {
        private final Pageable pageable;
        private final BoInquiryListDto.Request request;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindInquirie extends SynchronousQueryEvent<BoInquiryDetailDto.Response> {
        private final Long id;
    }
}
