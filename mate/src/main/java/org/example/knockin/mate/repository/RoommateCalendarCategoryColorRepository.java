package org.example.knockin.mate.repository;

import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.example.knockin.mate.entity.RoommateCalendarCategoryColor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoommateCalendarCategoryColorRepository extends JpaRepository<RoommateCalendarCategoryColor, Long> {
    List<RoommateCalendarCategoryColor> findByMyRoommateAndRoommateCalendarCategory(MyRoommate myRoommate, RoommateCalendarCategory roommateCalendarCategory);

    List<RoommateCalendarCategoryColor> findByMyRoommate(MyRoommate myRoommate);

    boolean existsByMyRoommateAndRoommateCalendarCategory(MyRoommate myRoommate, RoommateCalendarCategory category);
}
