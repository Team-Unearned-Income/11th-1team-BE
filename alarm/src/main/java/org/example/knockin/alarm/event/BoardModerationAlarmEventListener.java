package org.example.knockin.alarm.event;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.Alarm;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.entity.AlarmType;
import org.example.knockin.alarm.service.impl.AlarmServiceImpl;
import org.example.knockin.alarm.service.impl.PushNotificationServiceImpl;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BoardModerationAlarmEventListener {
    private final MemberRepository memberRepository;
    private final AlarmServiceImpl alarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    @EventListener
    public void handle(BoardModerationAlarmEvent event) {
        Member member = memberRepository.findById(event.getMemberId())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        Alarm alarm = Alarm.builder().title(event.getTitle()).contents(event.getContents())
                .isRead(false).memberId(member.getId()).expiredAt(LocalDateTime.now().plusDays(1))
                .type(AlarmType.DEFAULT).build();
        alarmService.sendToClient(member.getId(), event.getEventName(), alarm);
        pushNotificationService.send(member, AlarmSettingType.NOTIFICATION, event.getTitle(), event.getContents(), event.getDeepLink());
        event.complete(true);
    }
}
