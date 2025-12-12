package com.leasinggateway.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.leasinggateway.dto.primecord.ErrorResponse;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponseDTO<T> {
    private boolean success;
    private String message;
    private T data;
    private ErrorResponse error;

    public static <T> ResponseDTO<T> success(T data, String message) {
        ResponseDTO<T> response = new ResponseDTO<>();
        response.setSuccess(true);
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    // Для ошибок без данных
    public static <T> ResponseDTO<T> error(String message, String errorCode) {
        ResponseDTO<T> response = new ResponseDTO<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setError(new ErrorResponse(errorCode, message));
        return response;
    }

    // Для ошибок с данными
    public static <T> ResponseDTO<T> error(T data, String message, String errorCode) {
        ResponseDTO<T> response = new ResponseDTO<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setData(data);  // <-- добавляем данные
        response.setError(new ErrorResponse(errorCode, message));
        return response;
    }
}