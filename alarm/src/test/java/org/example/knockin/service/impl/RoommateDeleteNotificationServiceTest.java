package org.example.knockin.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDateTime;
import java.util.Optional;
import org.example.knockin.alarm.entity.Alarm;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.alarm.repository.AlarmSettingRepository;
import org.example.knockin.alarm.service.impl.AlarmServiceImpl;
import org.example.knockin.alarm.service.impl.FcmServiceImpl;
import org.example.knockin.alarm.service.impl.PushNotificationServiceImpl;
import org.example.knockin.alarm.service.impl.RoommateDeleteNotificationService;
import org.example.knockin.member.event.MemberFcmTokenQueryEvent;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class RoommateDeleteNotificationServiceTest {
    @Mock private AlarmServiceImpl alarmService;
    @Mock private AlarmSettingRepository settings;
    @Mock private FcmServiceImpl fcmService;
    @Mock private ApplicationEventPublisher publisher;

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void alwaysSavesAlarmAndSendsPushOnlyWhenEnabled(boolean enabled) {
        Long receiverId = 20L;
        PushNotificationServiceImpl pushService = new PushNotificationServiceImpl(settings, fcmService, publisher);
        RoommateDeleteNotificationService service = new RoommateDeleteNotificationService(alarmService, pushService);
        doAnswer(invocation -> {
            MemberFcmTokenQueryEvent event = invocation.getArgument(0);
            assertThat(event.getMemberId()).isEqualTo(receiverId);
            event.complete(Optional.of("receiver-token"));
            return null;
        }).when(publisher).publishEvent(any(MemberFcmTokenQueryEvent.class));
        given(settings.existsByMemberIdAndAlarmSettingTypeAndIsEnabledTrue(receiverId, AlarmSettingType.NOTIFICATION))
                .willReturn(enabled);
        LocalDateTime before = LocalDateTime.now();

        service.roommateDeleteNotification(receiverId, "요청자");

        ArgumentCaptor<Alarm> captor = ArgumentCaptor.forClass(Alarm.class);
        verify(alarmService).sendToClientAfterCommit(eq(receiverId), eq("DELETE"), captor.capture());
        Alarm alarm = captor.getValue();
        assertThat(alarm.getMemberId()).isEqualTo(receiverId);
        assertThat(alarm.getTitle()).isEqualTo("요청자님의 룸메이트 연결 해제");
        assertThat(alarm.getContents()).isEqualTo("요청자님이 룸메이트 연결을 해제했어요.");
        assertThat(alarm.getIsRead()).isFalse();
        assertThat(alarm.getType()).isEqualTo(AlarmType.DEFAULT);
        assertThat(alarm.getExpiredAt()).isBetween(before.plusDays(1), LocalDateTime.now().plusDays(1));
        if (enabled) {
            verify(fcmService).send("요청자님의 룸메이트 연결 해제", "요청자님이 룸메이트 연결을 해제했어요.",
                    "receiver-token", "knockinrn://mypage");
        } else {
            verifyNoInteractions(fcmService);
        }
    }
}
