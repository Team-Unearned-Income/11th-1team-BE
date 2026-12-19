package org.example.knockin.inquiry.service.impl;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.inquiry.dto.BoInquiryDetailDto;
import org.example.knockin.inquiry.dto.BoInquiryListDto;
import org.example.knockin.inquiry.dto.BoInquiryReplyDto;
import org.example.knockin.inquiry.entity.Inquiry;
import org.example.knockin.inquiry.entity.InquiryComment;
import org.example.knockin.inquiry.service.impl.InquiryServiceImpl;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InquiryBackOfficeService {
    private final InquiryServiceImpl inquiryService;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public BoInquiryReplyDto.Response saveInquiryReply(BoInquiryReplyDto.Request request, Long memberId) {
        Long authorId = new MemberBackOfficeEvents.RequireMember(memberId).publish(publisher);
        Inquiry inquiry = inquiryService.findInquiryById(request.getInquirieId());
        inquiryService.saveInquiryReply(InquiryComment.builder().memberId(authorId).inquiry(inquiry).contents(request.getContents()).build());
        return BoInquiryReplyDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public BoInquiryListDto.Response findInquirieList(Pageable pageable, BoInquiryListDto.Request request) {
        List<BoInquiryListDto.Response.InquiryItem> inquiryItemList = inquiryService.findBackOfficeInquirieList(
                pageable, request);
        return BoInquiryListDto.Response.builder().inquiries(inquiryItemList).build();
    }

    public BoInquiryDetailDto.Response findInquirie(Long id) {
        return BoInquiryDetailDto.Response.builder()
                .inquirie(inquiryService.findBackOfficeInquirie(id)).build();
    }
}
