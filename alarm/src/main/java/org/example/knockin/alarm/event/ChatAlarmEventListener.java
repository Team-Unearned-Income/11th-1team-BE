package org.example.knockin.alarm.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.service.impl.ChattingRequiredAlarmServiceImpl;
import org.example.knockin.alarm.service.impl.PushNotificationServiceImpl;
import org.example.knockin.global.entity.ChatAlarmTemplate;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatAlarmEventListener {
    private final MemberRepository memberRepository;
    private final BasicInformationServiceImpl basicInformationService;
    private final ChattingRequiredAlarmServiceImpl chattingRequiredAlarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    @EventListener
    public void handle(ChatMessagePushEvent event) {
        Member receiver = member(event.getReceiverId());
        Member sender = member(event.getSenderId());
        String senderName = basicInformationService.findLatestBasicInformation(sender.getId()).getName();
        ChatAlarmTemplate template = ChatAlarmTemplate.MESSAGE;
        pushNotificationService.send(receiver, AlarmSettingType.NOTIFICATION,
                template.formatTitle(senderName), template.formatContents(event.getContents()),
                template.formatDeepLink(event.getChatRoomId()));
        event.complete(true);
    }

    @EventListener
    public void handle(ChatRequestAlarmEvent event) {
        chattingRequiredAlarmService.send(member(event.getReceiverId()), member(event.getSenderId()),
                event.getRequestId(), event.getTemplate());
        event.complete(true);
    }

    private Member member(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
    }
}
