package org.example.knockin.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.example.knockin.global.api.CommonResponseHttpStatusAdvice;
import org.example.knockin.global.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

class MethodValidationExceptionTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ValidationController())
                .setControllerAdvice(new GlobalExceptionHandler(), new CommonResponseHttpStatusAdvice())
                .build();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 4})
    void invalidRequestParameterReturnsBadRequest(int count) throws Exception {
        mvc.perform(get("/validation/request").param("count", Integer.toString(count)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3})
    void validRequestParameterIsAccepted(int count) throws Exception {
        mvc.perform(get("/validation/request").param("count", Integer.toString(count)))
                .andExpect(status().isOk());
    }

    @Test
    void invalidReturnValueRemainsInternalServerError() throws Exception {
        mvc.perform(get("/validation/return"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @RestController
    static class ValidationController {
        @GetMapping("/validation/request")
        public Integer request(@RequestParam("count") @Min(1) @Max(3) Integer count) {
            return count;
        }

        @GetMapping("/validation/return")
        @Min(1)
        public Integer invalidReturn() {
            return 0;
        }
    }
}
