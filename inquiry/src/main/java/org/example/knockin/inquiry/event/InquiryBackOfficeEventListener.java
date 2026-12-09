package org.example.knockin.inquiry.event;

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
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InquiryBackOfficeEventListener {
    private final InquiryServiceImpl inquiryService;
    private final ApplicationEventPublisher publisher;

    @EventListener
    public void handle(InquiryBackOfficeEvents.SaveInquiryReply event) {
        BoInquiryReplyDto.Request request = event.getRequest();
        Long authorId = new MemberBackOfficeEvents.RequireMember(event.getMemberId()).publish(publisher);
        Inquiry inquiry = inquiryService.findInquiryById(request.getInquirieId());
        inquiryService.saveInquiryReply(InquiryComment.builder().memberId(authorId).inquiry(inquiry).contents(request.getContents()).build());
        event.complete(BoInquiryReplyDto.Response.builder().updatedAt(LocalDateTime.now()).build());
    }

    @EventListener
    public void handle(InquiryBackOfficeEvents.FindInquirieList event) {
        List<BoInquiryListDto.Response.InquiryItem> inquiryItemList = inquiryService.findBackOfficeInquirieList(
                event.getPageable(), event.getRequest());
        event.complete(BoInquiryListDto.Response.builder().inquiries(inquiryItemList).build());
    }

    @EventListener
    public void handle(InquiryBackOfficeEvents.FindInquirie event) {
        event.complete(BoInquiryDetailDto.Response.builder()
                .inquirie(inquiryService.findBackOfficeInquirie(event.getId())).build());
    }
}
