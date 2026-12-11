package org.example.knockin.inquiry.service.impl;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.seed.SeedDataEvents;
import org.example.knockin.inquiry.entity.Inquiry;
import org.example.knockin.inquiry.entity.InquiryCategory;
import org.example.knockin.inquiry.entity.InquiryComment;
import org.example.knockin.inquiry.repository.InquiryCategoryRepository;
import org.example.knockin.inquiry.repository.InquiryCommentRepository;
import org.example.knockin.inquiry.repository.InquiryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class InquirySeedDataService {

    private final InquiryCategoryRepository inquiryCategoryRepository;
    private final InquiryRepository inquiryRepository;
    private final InquiryCommentRepository inquiryCommentRepository;

    public Long createInquiries(SeedDataEvents.Members members) {

        InquiryCategory catAccount = InquiryCategory.builder().title("계정/인증").isDeleted(false).build();
        InquiryCategory catRoom = InquiryCategory.builder().title("방 등록/매칭").isDeleted(false).build();
        InquiryCategory catAbuse = InquiryCategory.builder().title("불량유저 신고").isDeleted(false).build();
        InquiryCategory catEtc = InquiryCategory.builder().title("기타 문의").isDeleted(false).build();
        InquiryCategory feedBack = InquiryCategory.builder().title("의견 남기기").isDeleted(false).build();

        inquiryCategoryRepository.saveAll(List.of(catAccount, catRoom, catAbuse, catEtc, feedBack));

        Inquiry inquiry1 = Inquiry.builder()
                .memberId(members.firstUserId())
                .inquiryCategory(catAccount)
                .title("신원 인증 처리 기간이 궁금합니다.")
                .contents("학생 인증 신청을 했는데 승인까지 보통 얼마나 걸리나요?")
                .isDeleted(false)
                .build();
        inquiryRepository.save(inquiry1);

        InquiryComment comment1 = InquiryComment.builder()
                .memberId(members.adminId())
                .inquiry(inquiry1)
                .contents("안녕하세요 김노크님! 신원 인증은 제출 후 영업일 기준 1~2일 이내에 검토 완료됩니다.")
                .isDeleted(false)
                .build();
        inquiryCommentRepository.save(comment1);

        return catAccount.getId();
    }

    public Boolean createLoadInquiries(List<Long> memberIds, Long adminId, Long inquiryCategoryId) {

        int recordCount = memberIds.size();
        InquiryCategory inquiryCategory = inquiryCategoryRepository.getReferenceById(inquiryCategoryId);

        List<Inquiry> inquiries = new ArrayList<>(recordCount);
        List<InquiryComment> inquiryComments = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            Inquiry inquiry = Inquiry.builder()
                    .memberId(memberIds.get(i))
                    .inquiryCategory(inquiryCategory)
                    .title("부하 테스트 문의 " + (i + 1))
                    .contents("nGrinder 문의 목록 테스트용 데이터입니다. " + (i + 1))
                    .isDeleted(false)
                    .build();
            inquiries.add(inquiry);
            inquiryComments.add(InquiryComment.builder()
                    .memberId(adminId)
                    .inquiry(inquiry)
                    .contents("부하 테스트 답변 " + (i + 1))
                    .isDeleted(false)
                    .build());
        }

        inquiryRepository.saveAll(inquiries);
        inquiryCommentRepository.saveAll(inquiryComments);

        return true;
    }

    public Boolean createLoadInquiryCategories(int recordCount) {

        List<InquiryCategory> inquiryCategories = new ArrayList<>(recordCount);

        for (int i = 1; i <= recordCount; i++) {
            inquiryCategories.add(InquiryCategory.builder().title("부하 테스트 문의 유형 " + i).isDeleted(false).build());
        }

        inquiryCategoryRepository.saveAll(inquiryCategories);

        return true;
    }

}
