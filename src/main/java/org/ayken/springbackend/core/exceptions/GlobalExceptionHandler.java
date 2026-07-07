package org.ayken.springbackend.core.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidation(
            MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .status(422)
                .message("Validation failed")
                .code("VALIDATION_ERROR")
                .timestamp(Instant.now())
                .path(request.getDescription(false))
                .errors(errors)
                .build();
        return ResponseEntity.unprocessableContent().body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGeneral(Exception ex, WebRequest request) {
        ResponseStatus statusAnnotation = AnnotationUtils.findAnnotation(ex.getClass(), ResponseStatus.class);

        if (statusAnnotation != null) {
            HttpStatus status = statusAnnotation.value();
            log.warn("Handled exception [{}] at [{}]: {}", ex.getClass().getSimpleName(),
                    request.getDescription(false), ex.getMessage());

            ErrorResponseDTO error = ErrorResponseDTO.builder()
                    .status(status.value())
                    .message(ex.getMessage())
                    .code(status.name())
                    .timestamp(Instant.now())
                    .path(request.getDescription(false))
                    .build();
            return ResponseEntity.status(status).body(error);
        }


        log.error("Unhandled exception at [{}]", request.getDescription(false), ex);

        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .status(500)
                .message("An unexpected error occurred")
                .code("INTERNAL_ERROR")
                .timestamp(Instant.now())
                .path(request.getDescription(false))
                .build();
        return ResponseEntity.status(500).body(error);
    }
}
