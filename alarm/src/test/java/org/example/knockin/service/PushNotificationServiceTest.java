package org.example.knockin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Optional;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.repository.AlarmSettingRepository;
import org.example.knockin.alarm.service.impl.FcmServiceImpl;
import org.example.knockin.alarm.service.impl.PushNotificationServiceImpl;
import org.example.knockin.global.entity.InquiryAlarmTemplate;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.event.MemberFcmTokenQueryEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
@DisplayName("푸시 알림 서비스")
class PushNotificationServiceTest {

    @Mock
    private AlarmSettingRepository alarmSettingRepository;

    @Mock
    private FcmServiceImpl fcmService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private PushNotificationServiceImpl pushNotificationService;

    @Test
    @DisplayName("FCM 토큰이 있고 알림 설정이 활성화되어 있으면 푸시 알림을 전송한다")
    void sendPushNotificationWhenEnabled() {
        // given
        Member receiver = member("fcm-token");
        given(alarmSettingRepository.existsByMemberIdAndAlarmSettingTypeAndIsEnabledTrue(
                receiver.getId(),
                AlarmSettingType.NOTIFICATION
        )).willReturn(true);

        // when
        pushNotificationService.send(
                receiver,
                AlarmSettingType.NOTIFICATION,
                "제목",
                "본문",
                "knockinrn://chat/10"
        );

        // then
        verify(fcmService).send(
                "제목",
                "본문",
                "fcm-token",
                "knockinrn://chat/10"
        );
    }

    @Test
    @DisplayName("알림 설정이 비활성화되어 있거나 없으면 푸시 알림을 전송하지 않는다")
    void doesNotSendPushNotificationWhenDisabled() {
        // given
        Member receiver = member("fcm-token");
        given(alarmSettingRepository.existsByMemberIdAndAlarmSettingTypeAndIsEnabledTrue(
                receiver.getId(),
                AlarmSettingType.NOTIFICATION
        )).willReturn(false);

        // when
        pushNotificationService.send(
                receiver,
                AlarmSettingType.NOTIFICATION,
                "제목",
                "본문",
                "knockinrn://chat/10"
        );

        // then
        verifyNoInteractions(fcmService);
    }

    @Test
    @DisplayName("FCM 토큰이 null이면 설정을 조회하거나 푸시 알림을 전송하지 않는다")
    void doesNotSendPushNotificationWhenTokenIsNull() {
        // given
        Member receiver = member(null);

        // when
        pushNotificationService.send(
                receiver,
                AlarmSettingType.NOTIFICATION,
                "제목",
                "본문",
                "knockinrn://chat/10"
        );

        // then
        verifyNoInteractions(alarmSettingRepository, fcmService);
    }

    @Test
    @DisplayName("FCM 토큰이 공백이면 설정을 조회하거나 푸시 알림을 전송하지 않는다")
    void doesNotSendPushNotificationWhenTokenIsBlank() {
        // given
        Member receiver = member(" ");

        // when
        pushNotificationService.send(
                receiver,
                AlarmSettingType.NOTIFICATION,
                "제목",
                "본문",
                "knockinrn://chat/10"
        );

        // then
        verifyNoInteractions(alarmSettingRepository, fcmService);
    }

    @Test
    @DisplayName("회원 ID로 조회한 토큰에 알림 템플릿을 적용해 푸시를 전송한다")
    void sendsTemplateNotificationByMemberId() {
        Long memberId = 1L;
        AlarmSettingType settingType = AlarmSettingType.NOTIFICATION;
        InquiryAlarmTemplate template = InquiryAlarmTemplate.INQUIRIE_REPLY;
        givenTokenForMember(memberId, "fcm-token");
        given(alarmSettingRepository.existsByMemberIdAndAlarmSettingTypeAndIsEnabledTrue(memberId, settingType))
                .willReturn(true);

        pushNotificationService.send(memberId, settingType, template);

        verify(fcmService).send(template.formatTitle(), template.formatContents(), "fcm-token", template.formatDeepLink());
    }

    @Test
    @DisplayName("회원 ID로 조회한 알림 설정이 비활성화되어 있으면 푸시를 전송하지 않는다")
    void doesNotSendNotificationByMemberIdWhenDisabled() {
        Long memberId = 1L;
        AlarmSettingType settingType = AlarmSettingType.NOTIFICATION;
        givenTokenForMember(memberId, "fcm-token");
        given(alarmSettingRepository.existsByMemberIdAndAlarmSettingTypeAndIsEnabledTrue(memberId, settingType))
                .willReturn(false);

        pushNotificationService.send(memberId, settingType, InquiryAlarmTemplate.INQUIRIE_REPLY);

        verifyNoInteractions(fcmService);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    @DisplayName("회원 ID로 조회한 토큰이 없거나 공백이면 설정을 조회하거나 푸시를 전송하지 않는다")
    void skipsNotificationByMemberIdWhenTokenHasNoText(String token) {
        Long memberId = 1L;
        givenTokenForMember(memberId, token);

        pushNotificationService.send(memberId, AlarmSettingType.NOTIFICATION, InquiryAlarmTemplate.INQUIRIE_REPLY);

        verifyNoInteractions(alarmSettingRepository, fcmService);
    }

    private void givenTokenForMember(Long memberId, String token) {
        willAnswer(invocation -> {
            MemberFcmTokenQueryEvent event = invocation.getArgument(0);
            assertThat(event.getMemberId()).isEqualTo(memberId);
            event.complete(Optional.ofNullable(token));
            return null;
        }).given(eventPublisher).publishEvent(any(MemberFcmTokenQueryEvent.class));
    }

    private Member member(String fcmToken) {
        return Member.builder()
                .id(1L)
                .fcmToken(fcmToken)
                .build();
    }
}
