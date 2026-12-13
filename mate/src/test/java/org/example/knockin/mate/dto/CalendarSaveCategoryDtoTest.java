package org.example.knockin.mate.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class CalendarSaveCategoryDtoTest {
    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @ParameterizedTest
    @MethodSource("invalidNames")
    void rejectsInvalidName(String name) {
        CalendarSaveCategoryDto.Request request = new CalendarSaveCategoryDto.Request(name, 1L);

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("name");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void rejectsMissingOrNonPositiveColorId(Long colorId) {
        CalendarSaveCategoryDto.Request request = new CalendarSaveCategoryDto.Request("장보기", colorId);

        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("colorId");
    }

    @Test
    void acceptsMaximumLengthNameAndPositiveColorId() {
        CalendarSaveCategoryDto.Request request = new CalendarSaveCategoryDto.Request("가".repeat(50), 1L);

        assertThat(validator.validate(request)).isEmpty();
    }

    private static Stream<String> invalidNames() {
        return Stream.of(null, "", "   ", "\t\n", "가".repeat(51));
    }
}
