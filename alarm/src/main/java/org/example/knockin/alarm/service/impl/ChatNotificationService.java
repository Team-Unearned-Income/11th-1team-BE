package org.example.knockin.alarm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.global.entity.ChatAlarmTemplate;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.event.MemberExistsQueryEvent;
import org.example.knockin.member.event.MemberLatestNameQueryEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatNotificationService {
    private final ApplicationEventPublisher eventPublisher;
    private final ChattingRequiredAlarmServiceImpl chattingRequiredAlarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    public void notifyMessage(Long receiverId, Long senderId, Long chatRoomId, String contents) {
        requireMember(receiverId);
        requireMember(senderId);
        String senderName = new MemberLatestNameQueryEvent(senderId).publish(eventPublisher);
        ChatAlarmTemplate template = ChatAlarmTemplate.MESSAGE;
        pushNotificationService.send(receiverId, AlarmSettingType.NOTIFICATION,
                template.formatTitle(senderName), template.formatContents(contents),
                template.formatDeepLink(chatRoomId));
    }

    public void notifyRequest(Long receiverId, Long senderId, Long requestId, String template) {
        requireMember(receiverId);
        requireMember(senderId);
        chattingRequiredAlarmService.send(receiverId, senderId,
                requestId, template);
    }

    private void requireMember(Long memberId) {
        new MemberExistsQueryEvent(memberId).publish(eventPublisher);
    }
}
