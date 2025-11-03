package com.example.recipies.configuration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Disabled("Covered by GlobalExceptionHandlerUnitTest without requiring validation provider")
class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders
                .standaloneSetup(new DummyErrorController(), new DummyValidationController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .setValidator(new LocalValidatorFactoryBean())
                .build();
    }

    @RestController
    @RequestMapping("/dummy")
    public static class DummyErrorController {
        @GetMapping("/generic")
        public String genericError() {
            throw new RuntimeException("boom");
        }
    }

    public static class CreateRequest {
        @NotNull(message = "name required")
        public String name;
    }

    @RestController
    @RequestMapping("/validate")
    public static class DummyValidationController {
        @PostMapping
        public String create(@Valid @RequestBody CreateRequest req) {
            return "ok";
        }
    }

    @Test
    void genericException_returns500WithBody() throws Exception {
        mockMvc.perform(get("/dummy/generic"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status", is(500)))
                .andExpect(jsonPath("$.message", containsString("boom")))
                .andExpect(jsonPath("$.path", is("/dummy/generic")));
    }

    @Test
    void validationException_returns400() throws Exception {
        mockMvc.perform(post("/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("name required")));
    }

    @Test
    void malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("Malformed JSON request")));
    }
}


