package org.example.knockin.alarm.service.impl;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.Alarm;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.global.entity.AuthenticateAlarmTemplate;
import org.example.knockin.global.entity.InquiryAlarmTemplate;
import org.example.knockin.global.entity.MemberAlarmTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountNotificationService {
    private final AlarmServiceImpl alarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    public void notifyInquiryReply(Long memberId) {
        Alarm alarm = Alarm.builder()
                .title(InquiryAlarmTemplate.INQUIRIE_REPLY.formatTitle())
                .contents(InquiryAlarmTemplate.INQUIRIE_REPLY.formatContents())
                .isRead(false)
                .memberId(memberId)
                .expiredAt(LocalDateTime.now().plusDays(1))
                .type(AlarmType.DEFAULT)
                .build();

        alarmService.sendToClientAfterCommit(memberId, InquiryAlarmTemplate.INQUIRIE_REPLY.name(), alarm);
        pushNotificationService.send(memberId, AlarmSettingType.NOTIFICATION, InquiryAlarmTemplate.INQUIRIE_REPLY);
    }

    public void notifyVerificationApproved(Long memberId) {
        Alarm alarm = Alarm.builder()
                .title(AuthenticateAlarmTemplate.SAVE_VERIFICATION.formatTitle())
                .contents(AuthenticateAlarmTemplate.SAVE_VERIFICATION.formatContents())
                .isRead(false)
                .memberId(memberId)
                .expiredAt(LocalDateTime.now().plusDays(1))
                .type(AlarmType.DEFAULT)
                .build();

        alarmService.sendToClientAfterCommit(memberId, AuthenticateAlarmTemplate.SAVE_VERIFICATION.name(), alarm);
        pushNotificationService.send(memberId, AlarmSettingType.NOTIFICATION, AuthenticateAlarmTemplate.SAVE_VERIFICATION);
    }

    public void notifyVerificationRejected(Long memberId, String rejectReason) {
        Alarm alarm = Alarm.builder()
                .title(AuthenticateAlarmTemplate.DELETE_VERIFICATION.formatTitle())
                .contents(AuthenticateAlarmTemplate.DELETE_VERIFICATION.formatContents(rejectReason))
                .isRead(false)
                .memberId(memberId)
                .expiredAt(LocalDateTime.now().plusDays(1))
                .type(AlarmType.DEFAULT)
                .build();

        alarmService.sendToClientAfterCommit(memberId, AuthenticateAlarmTemplate.DELETE_VERIFICATION.name(), alarm);
        pushNotificationService.send(memberId, AlarmSettingType.NOTIFICATION, AuthenticateAlarmTemplate.DELETE_VERIFICATION.formatTitle(), AuthenticateAlarmTemplate.DELETE_VERIFICATION.formatContents(rejectReason), AuthenticateAlarmTemplate.DELETE_VERIFICATION.formatDeepLink());
    }

    public void notifyMemberActivated(Long memberId) {
        Alarm alarm = Alarm.builder()
                .title(MemberAlarmTemplate.MEMBER_ACTIVE.formatTitle())
                .contents(MemberAlarmTemplate.MEMBER_ACTIVE.formatContents())
                .isRead(false)
                .memberId(memberId)
                .expiredAt(LocalDateTime.now().plusDays(1))
                .type(AlarmType.DEFAULT)
                .build();

        alarmService.sendToClientAfterCommit(memberId, MemberAlarmTemplate.MEMBER_ACTIVE.name(), alarm);
        pushNotificationService.send(memberId, AlarmSettingType.NOTIFICATION, MemberAlarmTemplate.MEMBER_ACTIVE.formatTitle(), MemberAlarmTemplate.MEMBER_ACTIVE.formatContents(), MemberAlarmTemplate.MEMBER_ACTIVE.formatDeepLink());
    }
}
