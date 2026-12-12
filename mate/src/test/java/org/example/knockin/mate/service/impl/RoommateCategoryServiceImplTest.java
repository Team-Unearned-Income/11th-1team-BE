package org.example.knockin.mate.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Optional;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MyRoommateErrorCode;
import org.example.knockin.mate.dto.CalendarSaveCategoryDto;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RoommateCalendarCategory;
import org.example.knockin.mate.entity.RoommateCalendarCategoryColor;
import org.example.knockin.mate.entity.RoommateCalendarColor;
import org.example.knockin.mate.repository.RoommateCalendarCategoryColorRepository;
import org.example.knockin.mate.repository.RoommateCalendarCategoryRepository;
import org.example.knockin.mate.repository.RoommateCalendarColorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RoommateCategoryServiceImplTest {
    @Mock private RoommateCalendarCategoryRepository categories;
    @Mock private RoommateCalendarCategoryColorRepository categoryColors;
    @Mock private RoommateCalendarColorRepository colors;
    @InjectMocks private RoommateCategoryServiceImpl service;

    @Test
    void savesCategoryAndAssociatesSelectedColorWithRoommates() {
        CalendarSaveCategoryDto.Request request = request();
        MyRoommate roommate = MyRoommate.builder().id(10L).build();
        RoommateCalendarColor color = RoommateCalendarColor.builder().id(5L).color("#123456").build();
        given(colors.findById(5L)).willReturn(Optional.of(color));
        given(categories.save(any(RoommateCalendarCategory.class))).willAnswer(invocation -> invocation.getArgument(0));

        service.save(request, roommate);

        ArgumentCaptor<RoommateCalendarCategoryColor> captor = ArgumentCaptor.forClass(RoommateCalendarCategoryColor.class);
        verify(categoryColors).save(captor.capture());
        RoommateCalendarCategoryColor saved = captor.getValue();
        assertThat(saved.getMyRoommate()).isSameAs(roommate);
        assertThat(saved.getRoommateCalendarColor()).isSameAs(color);
        assertThat(saved.getRoommateCalendarCategory().getName()).isEqualTo("장보기");
        assertThat(saved.getRoommateCalendarCategory().getIsDeleted()).isFalse();
        verify(categories).save(saved.getRoommateCalendarCategory());
    }

    @Test
    void missingColorReturnsColorNotFoundWithoutSavingCategory() {
        given(colors.findById(5L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.save(request(), MyRoommate.builder().id(10L).build()))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_COLOR_NOT_FOUND));
        verifyNoInteractions(categories, categoryColors);
    }

    @Test
    void deletesExistingCategoryUsingSoftDelete() {
        RoommateCalendarCategory category = RoommateCalendarCategory.builder().id(7L).name("장보기").build();
        given(categories.findById(7L)).willReturn(Optional.of(category));

        service.delete(7L);

        assertThat(category.getIsDeleted()).isTrue();
        verify(categories, never()).delete(any(RoommateCalendarCategory.class));
    }

    @Test
    void missingCategoryReturnsNotFound() {
        given(categories.findById(7L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(7L))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MyRoommateErrorCode.CALENDER_CATEGORY_NOT_FOUND));
    }

    private CalendarSaveCategoryDto.Request request() {
        return new CalendarSaveCategoryDto.Request("장보기", 5L);
    }
}
