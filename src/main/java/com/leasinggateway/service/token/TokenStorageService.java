package com.leasinggateway.service.token;

import com.leasinggateway.dto.token.AuthResponse;
import com.leasinggateway.dto.token.TokenStatus;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface TokenStorageService {

    /**
     * Возвращает валидный токен (из кеша или получает новый)
     */
    Mono<AuthResponse> getValidToken();

    /**
     * Принудительное обновление токена
     */
    Mono<AuthResponse> refreshToken();

    /**
     * Получить статус текущего токена
     */
    Mono<TokenStatus> getTokenStatus();

    Mono<Void> clearTokenCache();

    // Метод для получения информации о кеше (для мониторинга)
    Mono<Map<String, Object>> getCacheInfo();
}
