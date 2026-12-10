package org.example.knockin.alarm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.example.knockin.agreement.event.VerificationDeleteEvent;
import org.example.knockin.agreement.event.VerificationSaveEvent;
import org.example.knockin.alarm.entity.Alarm;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.alarm.entity.Notification;
import org.example.knockin.alarm.event.InquiryReplyEvent;
import org.example.knockin.alarm.repository.AlarmRepository;
import org.example.knockin.alarm.repository.NotificationRepository;
import org.example.knockin.alarm.service.impl.AlarmServiceImpl;
import org.example.knockin.alarm.service.impl.PushNotificationServiceImpl;
import org.example.knockin.alarm.service.impl.NotificationServiceImpl;
import org.example.knockin.meta.dto.BoNoticeDto;
import org.example.knockin.member.service.MemberStateActiveEvent;
import org.example.knockin.support.IsolatedExternalServices;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@IsolatedExternalServices
@SpringBootTest(properties = "seed.load-test.records-per-entity=0")
@ActiveProfiles("test")
class AlarmTransactionIntegrationTest {

    @Autowired private AlarmServiceImpl service;
    @Autowired private AlarmRepository alarms;
    @Autowired private ApplicationEventPublisher publisher;
    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private NotificationServiceImpl notificationService;
    @Autowired private NotificationRepository notifications;
    @MockitoBean private PushNotificationServiceImpl pushNotificationService;

    @ParameterizedTest
    @MethodSource("afterCommitEvents")
    void persistsAlarmAfterTheOriginalTransactionCommits(Object event) {
        long count = alarms.count();

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            publisher.publishEvent(event);
            assertThat(alarms.count()).isEqualTo(count);
            verifyNoInteractions(pushNotificationService);
        });

        assertThat(alarms.count()).isEqualTo(count + 1);
    }

    @ParameterizedTest
    @MethodSource("afterCommitEvents")
    void skipsAlarmAndPushWhenTheOriginalTransactionRollsBack(Object event) {
        long count = alarms.count();

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            publisher.publishEvent(event);
            status.setRollbackOnly();
        });

        assertThat(alarms.count()).isEqualTo(count);
        verifyNoInteractions(pushNotificationService);
    }

    @Test
    void synchronousAlarmStillRollsBackWithTheCaller() {
        long count = alarms.count();

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            service.sendToClient(999999L, "synchronous", alarm());
            assertThat(alarms.count()).isEqualTo(count + 1);
            status.setRollbackOnly();
        });

        assertThat(alarms.count()).isEqualTo(count);
    }

    @Test
    void synchronousAlarmCommitsWithoutAnExistingTransaction() {
        Alarm alarm = alarm();

        service.sendToClient(999999L, "synchronous", alarm);

        assertThat(alarms.existsById(alarm.getId())).isTrue();
    }

    @Test
    void noticeChangesPersistFromDirectServiceCalls() {
        Notification notification = notifications.save(Notification.builder()
                .memberId(1L).title("original").contents("original").build());

        notificationService.modifyNotice(notification.getId(), new BoNoticeDto.Request("changed", "contents"), 2L);

        Notification modified = notifications.findById(notification.getId()).orElseThrow();
        assertThat(modified.getTitle()).isEqualTo("changed");
        assertThat(modified.getMemberId()).isEqualTo(2L);

        notificationService.deleteNotice(notification.getId(), 3L);

        Notification deleted = notifications.findById(notification.getId()).orElseThrow();
        assertThat(deleted.getIsDeleted()).isTrue();
        assertThat(deleted.getMemberId()).isEqualTo(3L);
    }

    @Test
    void noticeChangesRollBackWithCaller() {
        Notification notification = notifications.save(Notification.builder()
                .memberId(1L).title("original").contents("original").build());

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            notificationService.modifyNotice(notification.getId(), new BoNoticeDto.Request("changed", "contents"), 2L);
            notificationService.deleteNotice(notification.getId(), 2L);
            status.setRollbackOnly();
        });

        Notification original = notifications.findById(notification.getId()).orElseThrow();
        assertThat(original.getTitle()).isEqualTo("original");
        assertThat(original.getIsDeleted()).isFalse();
        assertThat(original.getMemberId()).isEqualTo(1L);
    }

    private static Stream<Object> afterCommitEvents() {
        return Stream.of(new InquiryReplyEvent(999999L, 999999L),
                new VerificationSaveEvent(999999L),
                new VerificationDeleteEvent(999999L, "reason"),
                new MemberStateActiveEvent(999999L));
    }

    private Alarm alarm() {
        return Alarm.builder().memberId(999999L).title("notification").contents("contents")
                .expiredAt(LocalDateTime.now().plusDays(1)).type(AlarmType.DEFAULT).build();
    }
}
