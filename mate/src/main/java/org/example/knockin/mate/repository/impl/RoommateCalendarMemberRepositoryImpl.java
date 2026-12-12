package org.example.knockin.mate.repository.impl;

import static org.example.knockin.mate.entity.QRoommateCalendarMember.roommateCalendarMember;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.repository.RoommateCalendarMemberRepositoryCustom;
import org.example.knockin.mate.repository.row.DailyCalendarMemberRow;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoommateCalendarMemberRepositoryImpl implements RoommateCalendarMemberRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<DailyCalendarMemberRow> findDailyCalendarMembers(List<Long> calendarIds) {
        if (calendarIds.isEmpty()) {
            return List.of();
        }

        return jpaQueryFactory
                .select(Projections.constructor(
                        DailyCalendarMemberRow.class,
                        roommateCalendarMember.roommateCalendar.id,
                        roommateCalendarMember.id.memberId
                ))
                .from(roommateCalendarMember)
                .where(roommateCalendarMember.roommateCalendar.id.in(calendarIds))
                .orderBy(roommateCalendarMember.roommateCalendar.id.asc(), roommateCalendarMember.id.memberId.asc())
                .fetch();
    }
}
