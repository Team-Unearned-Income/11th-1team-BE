package org.example.knockin.inquiry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verifyNoInteractions;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.UUID;
import org.example.knockin.alarm.service.impl.PushNotificationServiceImpl;
import org.example.knockin.inquiry.dto.BoInquiryReplyDto;
import org.example.knockin.inquiry.entity.Inquiry;
import org.example.knockin.inquiry.entity.InquiryCategory;
import org.example.knockin.inquiry.repository.InquiryCategoryRepository;
import org.example.knockin.inquiry.repository.InquiryCommentRepository;
import org.example.knockin.inquiry.repository.InquiryRepository;
import org.example.knockin.inquiry.service.impl.InquiryBackOfficeService;
import org.example.knockin.inquiry.service.impl.InquiryServiceImpl;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.support.IsolatedExternalServices;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

@IsolatedExternalServices
@SpringBootTest(properties = "seed.load-test.records-per-entity=0")
@ActiveProfiles("test")
class InquiryBackOfficeTransactionIntegrationTest {

    @Autowired private InquiryBackOfficeService service;
    @Autowired private InquiryRepository inquiries;
    @Autowired private InquiryCategoryRepository categories;
    @Autowired private InquiryCommentRepository comments;
    @Autowired private MemberRepository members;
    @Autowired private PlatformTransactionManager transactionManager;
    @PersistenceContext private EntityManager entityManager;
    @MockitoSpyBean private InquiryServiceImpl inquiryService;
    @MockitoBean private PushNotificationServiceImpl pushNotificationService;

    @Test
    void loadsInquiryAndSavesReplyInTheSameTransaction() {
        Member author = author();
        Inquiry inquiry = inquiry(author.getId());
        long count = comments.count();
        doAnswer(invocation -> {
            assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isTrue();
            Inquiry loaded = (Inquiry) invocation.callRealMethod();
            assertThat(entityManager.contains(loaded)).isTrue();
            return loaded;
        }).when(inquiryService).findInquiryById(inquiry.getId());

        service.saveInquiryReply(new BoInquiryReplyDto.Request(inquiry.getId(), "reply"), author.getId());

        assertThat(comments.count()).isEqualTo(count + 1);
    }

    @Test
    void rollsBackReplyAndSkipsNotificationWhenCallerRollsBack() {
        Member author = author();
        Inquiry inquiry = inquiry(author.getId());
        long count = comments.count();

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            service.saveInquiryReply(new BoInquiryReplyDto.Request(inquiry.getId(), "reply"), author.getId());
            assertThat(comments.count()).isEqualTo(count + 1);
            verifyNoInteractions(pushNotificationService);
            status.setRollbackOnly();
        });

        assertThat(comments.count()).isEqualTo(count);
        verifyNoInteractions(pushNotificationService);
    }

    private Member author() {
        return members.save(Member.builder().providerId(UUID.randomUUID().toString())
                .providerType(LoginProviderType.KAKAO).role(MemberRole.ADMIN).build());
    }

    private Inquiry inquiry(Long memberId) {
        InquiryCategory category = categories.save(InquiryCategory.builder().title("category").build());
        return inquiries.save(Inquiry.builder().memberId(memberId).inquiryCategory(category)
                .title("question").contents("contents").build());
    }
}
