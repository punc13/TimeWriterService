package com.leasinggateway.exception;

import com.leasinggateway.dto.primecord.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PcServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleServiceUnavailable(
            PcServiceUnavailableException ex
    ) {
        log.error("PrimeCord недоступен: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse(
                        "AUTH_001",
                        ex.getMessage()
                ));
    }

    @ExceptionHandler(PcAuthException.class)
    public ResponseEntity<ErrorResponse> handleAuthError(
            PcAuthException ex
    ) {
        log.warn("Ошибка авторизации: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(
                        "AUTH_002",
                        ex.getMessage()
                ));
    }

    // fallback — на всякий случай
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericError(
            Exception ex
    ) {
        log.error("Необработанная ошибка: {}", ex.getMessage(), ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                        "UNKNOWN_ERROR",
                        ex.getMessage()
                ));
    }
}
