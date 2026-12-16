package org.example.knockin.inquiry.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.inquiry.dto.BoInquiryDetailDto;
import org.example.knockin.inquiry.dto.BoInquiryListDto;
import org.example.knockin.inquiry.dto.InquiryCategoryListDto;
import org.example.knockin.inquiry.dto.InquiryDetailDto;
import org.example.knockin.inquiry.dto.InquiryDto;
import org.example.knockin.inquiry.dto.InquiryListDto;
import org.example.knockin.inquiry.entity.Inquiry;
import org.example.knockin.inquiry.entity.InquiryCategory;
import org.example.knockin.inquiry.entity.InquiryComment;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.InquiryErrorCode;
import org.example.knockin.inquiry.repository.InquiryCategoryRepository;
import org.example.knockin.inquiry.repository.InquiryCommentRepository;
import org.example.knockin.inquiry.repository.InquiryRepository;
import org.example.knockin.alarm.event.InquiryReplyEvent;
import org.example.knockin.member.event.MemberIdsByNameQueryEvent;
import org.example.knockin.member.event.MemberLatestNameQueryEvent;
import org.example.knockin.member.event.MemberNamesQueryEvent;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.example.knockin.inquiry.service.InquiryService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InquiryServiceImpl implements InquiryService {
    private final InquiryCategoryRepository inquiryCategoryRepository;
    private final InquiryRepository inquiryRepository;
    private final InquiryCommentRepository inquiryCommentRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void saveInquiry(InquiryDto.Request request, Long memberId) {
        InquiryCategory inquiryCategory = inquiryCategoryRepository.findById(request.getCategoryId()).orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_CATEGORY_NOT_FOUND));
        inquiryRepository.save(Inquiry.builder().inquiryCategory(inquiryCategory).memberId(memberId).title(request.getTitle()).contents(request.getContents()).build());
    }

    @Override
    @Transactional
    public InquiryDto.Response saveInquiryLogic(InquiryDto.Request request, Long memberId) {
        saveInquiry(request, memberId);
        return InquiryDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Override
    public InquiryCategoryListDto.Response findInquiryCategoryList() {
        List<InquiryCategoryListDto.Response.Category> categoryList = inquiryCategoryRepository.findAllByIsDeleted(false).stream().map(item -> InquiryCategoryListDto.Response.Category.builder().id(item.getId()).name(item.getTitle()).build()).toList();
        return InquiryCategoryListDto.Response.builder().inquirieCategorys(categoryList).build();
    }

    @Override
    public InquiryListDto.Response findInquiryList(Pageable pageable, Long memberId) {
        List<InquiryListDto.Response.InquiryItem> inquiryItemList = inquiryRepository.findMyInquiryList(false, memberId, pageable);
        if (!inquiryItemList.isEmpty()) {
            String writer = new MemberLatestNameQueryEvent(memberId).publish(eventPublisher);
            inquiryItemList.forEach(item -> item.setWriter(writer));
        }
        return InquiryListDto.Response.builder().inquiries(inquiryItemList).build();
    }

    @Override
    public InquiryDetailDto.Response findInquiry(Long inquiryId, Long memberId) {
        InquiryDetailDto.Response.InquiryDetail detail = inquiryRepository.findMyInquiry(false, memberId, inquiryId);
        if (detail != null) detail.setWriter(new MemberLatestNameQueryEvent(memberId).publish(eventPublisher));
        return InquiryDetailDto.Response.builder().inquirie(detail).build();
    }

    @Override
    @Transactional
    public InquiryComment saveInquiryReply(InquiryComment inquiryComment) {
        InquiryComment inquiryCommentEntity = inquiryCommentRepository.save(inquiryComment);

        Long memberId = inquiryCommentEntity.getInquiry().getMemberId();
        Long inquiryId = inquiryCommentEntity.getInquiry().getId();
        eventPublisher.publishEvent(new InquiryReplyEvent(memberId, inquiryId));

        return inquiryCommentEntity;
    }

    @Override
    public Inquiry findInquiryById(Long inquiryId) {
        return inquiryRepository.findByIdAndIsDeleted(inquiryId, false).orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_NOT_FOUND));
    }

    @Override
    public List<BoInquiryListDto.Response.InquiryItem> findBackOfficeInquirieList(Pageable pageable, BoInquiryListDto.Request request) {
        List<Long> matchingMemberIds = request.getSearchKeyword() == null || request.getSearchKeyword().isBlank()
                ? List.of() : new MemberIdsByNameQueryEvent(request.getSearchKeyword()).publish(eventPublisher);
        List<BoInquiryListDto.Response.InquiryItem> rows = inquiryRepository.findBackOfficeInquirieList(pageable, request, matchingMemberIds);
        Map<Long, Long> authorIds = inquiryRepository.findAllById(rows.stream()
                        .map(BoInquiryListDto.Response.InquiryItem::getId).toList()).stream()
                .collect(Collectors.toMap(Inquiry::getId, Inquiry::getMemberId));
        Map<Long, String> names = memberNames(List.copyOf(authorIds.values()));
        rows.forEach(row -> row.setWriter(names.get(authorIds.get(row.getId()))));
        return rows;
    }

    @Override
    public BoInquiryDetailDto.Response.InquiryDetail findBackOfficeInquirie(Long id) {
        BoInquiryDetailDto.Response.InquiryDetail inquiryDetail = inquiryRepository.findBackOfficeInquirie(id);
        if (inquiryDetail == null) return null;
        List<BoInquiryDetailDto.Response.InquiryDetail.Reply> replies = inquiryRepository.findBackOfficeInquirieReply(id);
        Map<Long, Long> replyAuthorIds = inquiryCommentRepository.findAllById(replies.stream()
                        .map(BoInquiryDetailDto.Response.InquiryDetail.Reply::getId).toList()).stream()
                .collect(Collectors.toMap(InquiryComment::getId, InquiryComment::getMemberId));
        Long authorId = inquiryRepository.findById(id).orElseThrow().getMemberId();
        Map<Long, String> names = memberNames(java.util.stream.Stream.concat(
                java.util.stream.Stream.of(authorId), replyAuthorIds.values().stream()).toList());
        inquiryDetail.setWriter(names.get(authorId));
        replies.forEach(reply -> reply.setWriter(names.get(replyAuthorIds.get(reply.getId()))));
        inquiryDetail.setReply(replies);
        return inquiryDetail;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteForMembers(List<Long> memberIds) {
        inquiryRepository.deleteByMemberIds(memberIds);
    }

    private Map<Long, String> memberNames(List<Long> memberIds) {
        if (memberIds.isEmpty()) return Map.of();
        return new MemberNamesQueryEvent(memberIds.stream().distinct().toList()).publish(eventPublisher).stream()
                .filter(row -> row.name() != null)
                .collect(Collectors.toMap(MemberWithNameRow::id, MemberWithNameRow::name, (first, ignored) -> first));
    }
}
