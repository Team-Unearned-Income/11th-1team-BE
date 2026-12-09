package org.example.knockin.mate.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roommate_calendar_color")
public class RoommateCalendarColor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20, nullable = false, unique = true)
    private String color;
}
