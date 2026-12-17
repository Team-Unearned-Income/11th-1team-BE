package org.example.knockin.mate.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.event.DailyCalendarMemberDto;
import org.example.knockin.mate.entity.RoommateCalendar;
import org.example.knockin.mate.entity.RoommateCalendarMember;
import org.example.knockin.mate.entity.RoommateCalendarMemberId;
import org.example.knockin.mate.repository.RoommateCalendarMemberRepository;
import org.example.knockin.mate.repository.row.DailyCalendarMemberRow;
import org.example.knockin.member.event.MemberNamesQueryEvent;
import org.example.knockin.member.repository.row.MemberWithNameRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoommateCalendarMemberServiceImpl {

    private final RoommateCalendarMemberRepository roommateCalendarMemberRepository;
    private final ApplicationEventPublisher eventPublisher;

    public List<RoommateCalendarMember> saveAll(RoommateCalendar calendar, List<Long> memberIds) {
        List<RoommateCalendarMember> calendarMembers = memberIds.stream()
                .map(memberId -> RoommateCalendarMember.of(calendar, memberId))
                .toList();
        return roommateCalendarMemberRepository.saveAll(calendarMembers);
    }

    public List<RoommateCalendarMember> findByRoommateCalendar(RoommateCalendar calendar) {
        return roommateCalendarMemberRepository.findByRoommateCalendar(calendar);
    }

    public List<RoommateCalendarMember> findByRoommateCalendarId(Long calendarId) {
        return roommateCalendarMemberRepository.findByRoommateCalendarId(calendarId);
    }

    public void deleteByCalendarIdAndMemberId(Long roommateCalendarId, Long memberId) {
        RoommateCalendarMemberId id = RoommateCalendarMemberId.builder()
                .memberId(memberId)
                .roommateCalendarId(roommateCalendarId)
                .build();
        roommateCalendarMemberRepository.deleteById(id);
    }

    public List<DailyCalendarMemberDto> findDailyCalendarMembers(List<Long> calendarIds) {
        List<DailyCalendarMemberRow> participants = roommateCalendarMemberRepository.findDailyCalendarMembers(calendarIds);
        if (participants.isEmpty()) {
            return List.of();
        }
        List<Long> memberIds = participants.stream().map(DailyCalendarMemberRow::memberId).distinct().toList();
        List<MemberWithNameRow> members = new MemberNamesQueryEvent(memberIds).publish(eventPublisher);
        Map<Long, String> names = new HashMap<>();
        members.forEach(member -> names.put(member.id(), member.name()));
        return participants.stream()
                .map(participant -> new DailyCalendarMemberDto(participant.calendarId(), participant.memberId(),
                        names.get(participant.memberId())))
                .toList();
    }
}
