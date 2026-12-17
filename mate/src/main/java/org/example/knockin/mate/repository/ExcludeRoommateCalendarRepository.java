package org.example.knockin.mate.repository;

import org.example.knockin.mate.entity.ExcludeRoommateCalendar;
import org.example.knockin.mate.entity.RepeatRoommateCalendar;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExcludeRoommateCalendarRepository extends JpaRepository<ExcludeRoommateCalendar, Long>, ExcludeRoommateCalendarRepositoryCustom {
    void deleteByRepeatRoommateCalendar(RepeatRoommateCalendar repeatCalendar);
}
