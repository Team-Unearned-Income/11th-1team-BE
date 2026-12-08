package org.example.knockin.member.event;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.MemberRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberFcmTokenQueryEventListener {

    private final MemberRepository memberRepository;

    @EventListener
    public void handle(MemberFcmTokenQueryEvent event) {
        Member member = memberRepository.findById(event.getMemberId())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));

        event.complete(Optional.ofNullable(member.getFcmToken()));
    }
}
