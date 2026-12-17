
package com.revive.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class AiExceptionHandler {

    @ExceptionHandler(AiInvalidRequestException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequest(
            AiInvalidRequestException exception) {

        return ResponseEntity.badRequest()
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(AiRateLimitException.class)
    public ResponseEntity<Map<String, String>> handleRateLimit(
            AiRateLimitException exception) {

        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(AiProviderException.class)
    public ResponseEntity<Map<String, String>> handleProvider(
            AiProviderException exception) {

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "error",
                        "AI service is temporarily unavailable. Please try again later."
                ));
    }
}
