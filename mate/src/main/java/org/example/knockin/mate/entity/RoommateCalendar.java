package org.example.knockin.mate.entity;

import jakarta.persistence.*;
import java.time.Duration;
import lombok.*;
import org.example.knockin.global.entity.BaseEntity;
import org.example.knockin.mate.dto.CalendarDto;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "roommate_calendar")
public class RoommateCalendar extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "my_roommate_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private MyRoommate myRoommate;

    @Column(name = "member_id", nullable = false, comment = "작성자")
    private Long memberId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "roommate_calendar_category_id", nullable = false)
    private RoommateCalendarCategory roommateCalendarCategory;

    @Column(name = "title", nullable = false, length = 50)
    private String title;

    @Column(name = "contents", length = 500)
    private String contents;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "is_all_day", nullable = false)
    private Boolean isAllDay;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @PrePersist
    private void inferAllDayIfMissing() {
        // 시드 데이터와 반복 일정 분리 등 기존 저장 경로에서만 시간 비교로 보완한다.
        if (isAllDay == null) {
            isAllDay = isAllDay(startDate, endDate);
        }
    }

    public void modify(CalendarDto.CalendarInfoDto calendarInfo) {
        this.title = calendarInfo.getTitle();
        this.contents = calendarInfo.getContents();
        this.startDate = calendarInfo.getStartDate();
        this.endDate = calendarInfo.getEndDate();
    }

    public boolean isOwner(Long memberId) {
        return Objects.equals(this.memberId, memberId);
    }

    public void softDelete() {
        this.isDeleted = true;
    }

    public static boolean isAllDay(LocalDateTime startDate, LocalDateTime endDate) {
        return Duration.between(startDate, endDate).isZero();
    }
}
