package org.example.knockin.mate.repository;

import java.util.Optional;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoommateCalendarCategoryRepository extends JpaRepository<RoommateCalendarCategory, Long> {
    Optional<RoommateCalendarCategory> findByIdAndIsDeletedFalse(Long id);
}
