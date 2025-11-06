package com.example.recipies.configuration;

import com.example.recipies.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerUnitTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFound_returns404() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/x");

        ResponseEntity<Map<String, Object>> resp = handler.handleNotFound(new ResourceNotFoundException("missing"), request);

        assertThat(resp.getStatusCode().value()).isEqualTo(404);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().get("message")).isEqualTo("missing");
        assertThat(resp.getBody().get("path")).isEqualTo("/x");
    }

    @Test
    void handleValidation_returns400_firstMessage() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/y");

        BeanPropertyBindingResult br = new BeanPropertyBindingResult(new Object(), "obj");
        br.addError(new ObjectError("obj", "name required"));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(br);

        ResponseEntity<Map<String, Object>> resp = handler.handleValidation(ex, request);

        assertThat(resp.getStatusCode().value()).isEqualTo(400);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().get("message")).isEqualTo("name required");
        assertThat(resp.getBody().get("path")).isEqualTo("/y");
    }

    @Test
    void handleBadRequest_returns400_malformedJson() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/z");

        ResponseEntity<Map<String, Object>> resp = handler.handleBadRequest(new HttpMessageNotReadableException("bad"), request);

        assertThat(resp.getStatusCode().value()).isEqualTo(400);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().get("message")).isEqualTo("Malformed JSON request");
        assertThat(resp.getBody().get("path")).isEqualTo("/z");
    }

    @Test
    void handleGeneric_returns500() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/g");

        ResponseEntity<Map<String, Object>> resp = handler.handleGeneric(new RuntimeException("boom"), request);

        assertThat(resp.getStatusCode().value()).isEqualTo(500);
        assertThat(resp.getBody()).isNotNull();
        assertThat((String) resp.getBody().get("message")).contains("boom");
        assertThat(resp.getBody().get("path")).isEqualTo("/g");
    }
}




