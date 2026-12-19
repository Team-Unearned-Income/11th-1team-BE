package org.example.knockin.mate.repository;

import org.example.knockin.mate.entity.ExcludeRoommateCalendar;
import org.example.knockin.mate.entity.RepeatRoommateCalendar;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExcludeRoommateCalendarRepository extends JpaRepository<ExcludeRoommateCalendar, Long>, ExcludeRoommateCalendarRepositoryCustom {
    void deleteByRepeatRoommateCalendar(RepeatRoommateCalendar repeatCalendar);
    boolean existsByRepeatRoommateCalendarAndExcludeAt(RepeatRoommateCalendar repeatCalendar, LocalDateTime excludeAt);
    List<ExcludeRoommateCalendar> findAllByRepeatRoommateCalendar(RepeatRoommateCalendar repeatCalendar);
}
