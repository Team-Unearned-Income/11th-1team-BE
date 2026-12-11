package org.example.knockin.alarm.service.impl;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.Alarm;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BoardModerationNotificationService {
    private final MemberRepository memberRepository;
    private final AlarmServiceImpl alarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    public void notifyModeration(Long memberId, String title, String contents, String eventName, String deepLink) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        Alarm alarm = Alarm.builder().title(title).contents(contents)
                .isRead(false).memberId(member.getId()).expiredAt(LocalDateTime.now().plusDays(1))
                .type(AlarmType.DEFAULT).build();
        alarmService.sendToClient(member.getId(), eventName, alarm);
        pushNotificationService.send(member, AlarmSettingType.NOTIFICATION, title, contents, deepLink);
    }
}
