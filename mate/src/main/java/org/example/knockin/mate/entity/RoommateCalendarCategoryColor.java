package org.example.knockin.mate.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roommate_calendar_category_color",  uniqueConstraints = {
        @UniqueConstraint(name = "uk_calendar_color_category_roommate", columnNames = {
                "roommateCalendarColor",
                "roommateCalendarCategory",
                "myRoommate"})
})
public class RoommateCalendarCategoryColor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "roommateCalendarColor", nullable = false)
    private RoommateCalendarColor roommateCalendarColor;

    @ManyToOne
    @JoinColumn(name = "roommateCalendarCategory", nullable = false)
    private RoommateCalendarCategory roommateCalendarCategory;

    @ManyToOne
    @JoinColumn(name = "myRoommate", nullable = false)
    private MyRoommate myRoommate;
}
