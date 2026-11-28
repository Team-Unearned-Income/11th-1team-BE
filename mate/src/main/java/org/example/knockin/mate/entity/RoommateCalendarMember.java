package org.example.knockin.mate.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RoommateCalendarMember {
    @EmbeddedId
    private RoommateCalendarMemberId id;

    @MapsId("roommateCalendarId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "my_roommate_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RoommateCalendar roommateCalendar;

    public static RoommateCalendarMember of(RoommateCalendar roommateCalendar, Long memberId) {
        RoommateCalendarMemberId id = RoommateCalendarMemberId.builder()
                .memberId(memberId)
                .roommateCalendarId(roommateCalendar.getId())
                .build();

        return RoommateCalendarMember.builder()
                .id(id)
                .roommateCalendar(roommateCalendar)
                .build();
    }

    public Long getMemberId() {
        return this.getId().getMemberId();
    }
}
