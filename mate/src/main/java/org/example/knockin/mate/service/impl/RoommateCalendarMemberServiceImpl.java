package org.example.knockin.mate.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.entity.RoommateCalendar;
import org.example.knockin.mate.entity.RoommateCalendarMember;
import org.example.knockin.mate.entity.RoommateCalendarMemberId;
import org.example.knockin.mate.repository.RoommateCalendarMemberRepository;
import org.example.knockin.mate.repository.row.DailyCalendarMemberRow;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoommateCalendarMemberServiceImpl {

    private final RoommateCalendarMemberRepository roommateCalendarMemberRepository;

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

    public List<DailyCalendarMemberRow> findDailyCalendarMembers(List<Long> calendarIds) {
        return roommateCalendarMemberRepository.findDailyCalendarMembers(calendarIds);
    }
}
