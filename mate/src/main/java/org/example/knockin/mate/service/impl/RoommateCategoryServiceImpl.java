package org.example.knockin.mate.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MyRoommateErrorCode;
import org.example.knockin.mate.dto.CalendarInfoDto;
import org.example.knockin.mate.dto.CalendarSaveCategoryDto;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.example.knockin.mate.entity.RoommateCalendarCategoryColor;
import org.example.knockin.mate.entity.RoommateCalendarColor;
import org.example.knockin.mate.repository.RoommateCalendarCategoryColorRepository;
import org.example.knockin.mate.repository.RoommateCalendarCategoryRepository;
import org.example.knockin.mate.repository.RoommateCalendarColorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoommateCategoryServiceImpl {
    private final RoommateCalendarCategoryRepository roommateCalendarCategoryRepository;
    private final RoommateCalendarCategoryColorRepository roommateCalendarCategoryColorRepository;
    private final RoommateCalendarColorRepository roommateCalendarColorRepository;

    public void save(CalendarSaveCategoryDto.Request request, MyRoommate myRoommate) {
        RoommateCalendarColor roommateCalendarColor = roommateCalendarColorRepository.findById(request.getColorId()).orElseThrow(() -> new BusinessException(MyRoommateErrorCode.CALENDER_COLOR_NOT_FOUND));
        RoommateCalendarCategory roommateCalendarCategory = roommateCalendarCategoryRepository.save(RoommateCalendarCategory.builder().name(request.getName()).build());
        roommateCalendarCategoryColorRepository.save(RoommateCalendarCategoryColor.builder().myRoommate(myRoommate).roommateCalendarCategory(roommateCalendarCategory).roommateCalendarColor(roommateCalendarColor).build());
    }

    public void delete(Long categoryId) {
        RoommateCalendarCategory roommateCalendarCategory = roommateCalendarCategoryRepository.findById(categoryId).orElseThrow(() -> new BusinessException(MyRoommateErrorCode.CALENDER_CATEGORY_NOT_FOUND));
        roommateCalendarCategory.delete();
    }

    public List<CalendarInfoDto.Response.Category> findRoommateCalendarCategory(MyRoommate myRoommate) {
        List<RoommateCalendarCategoryColor> roommateCalendarCategoryColors = roommateCalendarCategoryColorRepository.findByMyRoommate(myRoommate);
        return roommateCalendarCategoryColors.stream().map(item -> CalendarInfoDto.Response.Category.builder().name(item.getRoommateCalendarCategory().getName())
                .color(item.getRoommateCalendarColor().getColor()).categoryId(item.getRoommateCalendarCategory().getId()).build()).toList();
    }
}
