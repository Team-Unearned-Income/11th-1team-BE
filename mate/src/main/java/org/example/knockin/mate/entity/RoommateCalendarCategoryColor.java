package org.example.knockin.mate.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Builder
@Table(name = "roommate_calendar_category_color",  uniqueConstraints = {
        @UniqueConstraint(name = "uk_calendar_color_category_roommate", columnNames = {
                "roommate_calendar_color_id",
                "roommate_calendar_category_id",
                "my_roommate_id"})
})
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RoommateCalendarCategoryColor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "roommate_calendar_color_id", nullable = false)
    private RoommateCalendarColor roommateCalendarColor;

    @ManyToOne
    @JoinColumn(name = "roommate_calendar_category_id", nullable = false)
    private RoommateCalendarCategory roommateCalendarCategory;

    @ManyToOne
    @JoinColumn(name = "my_roommate_id", nullable = false)
    private MyRoommate myRoommate;
}
