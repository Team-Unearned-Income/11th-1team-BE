package org.example.knockin.mate.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MyRoommateErrorCode;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.example.knockin.mate.repository.RoommateCalendarCategoryRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoommateCalendarCategoryServiceImpl {

    private final RoommateCalendarCategoryRepository roommateCalendarCategoryRepository;

    public RoommateCalendarCategory save(String name) {
        RoommateCalendarCategory category = RoommateCalendarCategory.builder()
                .name(name)
                .build();
        return roommateCalendarCategoryRepository.save(category);
    }

    public RoommateCalendarCategory findByIdOrThrowElse(Long id) {
        return roommateCalendarCategoryRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new BusinessException(MyRoommateErrorCode.CALENDER_CATEGORY_NOT_FOUND));
    }
}
