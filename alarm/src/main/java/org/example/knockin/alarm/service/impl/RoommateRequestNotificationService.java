package org.example.knockin.alarm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoommateRequestNotificationService {
    private final MemberRepository memberRepository;
    private final RoommateMatchingRequiredAlarmServiceImpl roommateMatchingRequiredAlarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    public void notifyRequest(Long receiverId, Long requestId, String title, String contents, String deepLink) {
        Member receiver = memberRepository.findById(receiverId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
        roommateMatchingRequiredAlarmService.send(receiver, title, contents, requestId);
        pushNotificationService.send(receiver, AlarmSettingType.NOTIFICATION,
                title, contents, deepLink);
    }
}
