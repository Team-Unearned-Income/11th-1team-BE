package org.example.knockin.mate.repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RoommateCalendar;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoommateCalendarRepository extends JpaRepository<RoommateCalendar, Long>, RoommateCalendarRepositoryCustom {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from RoommateCalendar c where c.id = :id and c.isDeleted = false")
    Optional<RoommateCalendar> findActiveByIdForUpdate(@Param("id") Long id);

    List<RoommateCalendar> findByMyRoommate(MyRoommate myRoommate);
}