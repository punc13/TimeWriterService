package com.leasinggateway.dto.primecord;

import lombok.Data;

import java.time.Instant;

@Data
public class ErrorResponse {
    private String errorCode;
    private String message;
    private Instant timestamp;
    private String suggestion;

    public ErrorResponse(String errorCode, String message) {
        this.errorCode = errorCode;
        this.message = message;
        this.timestamp = Instant.now();
        this.suggestion = getSuggestionByErrorCode(errorCode);
    }

    private String getSuggestionByErrorCode(String errorCode) {
        return switch (errorCode) {
            case "AUTH_001" -> "Проверьте доступность сервиса Prime Cord и повторите попытку позже";
            case "AUTH_002" -> "Убедитесь в правильности логина и пароля";
            case "NETWORK_001" -> "Проверьте интернет-соединение и доступность внешнего сервиса";
            default -> "Обратитесь к администратору системы";
        };
    }
}
