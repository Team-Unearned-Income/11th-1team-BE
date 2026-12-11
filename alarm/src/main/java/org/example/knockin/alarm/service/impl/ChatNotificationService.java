package org.example.knockin.alarm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.global.entity.ChatAlarmTemplate;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatNotificationService {
    private final MemberRepository memberRepository;
    private final BasicInformationServiceImpl basicInformationService;
    private final ChattingRequiredAlarmServiceImpl chattingRequiredAlarmService;
    private final PushNotificationServiceImpl pushNotificationService;

    public void notifyMessage(Long receiverId, Long senderId, Long chatRoomId, String contents) {
        Member receiver = member(receiverId);
        Member sender = member(senderId);
        String senderName = basicInformationService.findLatestBasicInformation(sender.getId()).getName();
        ChatAlarmTemplate template = ChatAlarmTemplate.MESSAGE;
        pushNotificationService.send(receiver, AlarmSettingType.NOTIFICATION,
                template.formatTitle(senderName), template.formatContents(contents),
                template.formatDeepLink(chatRoomId));
    }

    public void notifyRequest(Long receiverId, Long senderId, Long requestId, String template) {
        chattingRequiredAlarmService.send(member(receiverId), member(senderId),
                requestId, template);
    }

    private Member member(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
    }
}
