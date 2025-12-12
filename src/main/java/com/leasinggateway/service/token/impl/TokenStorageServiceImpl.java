package com.leasinggateway.service.token.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leasinggateway.config.PCConfig;
import com.leasinggateway.dto.token.AuthRequest;
import com.leasinggateway.dto.token.AuthResponse;
import com.leasinggateway.dto.token.TokenStatus;
import com.leasinggateway.exception.PcAuthException;
import com.leasinggateway.exception.PcServiceUnavailableException;
import com.leasinggateway.service.token.TokenStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.leasinggateway.constant.Constant.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenStorageServiceImpl implements TokenStorageService {

    private final WebClient webClient;
    private final PCConfig config;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<AuthResponse> getValidToken() {
        return getCachedToken()
                .switchIfEmpty(fetchAndCacheToken())
                .doOnNext(response -> {
                    if (response.getAccessToken() == null || response.getAccessToken().isEmpty()) {
                        log.error("❌ Получен пустой токен!");
                    }
                });
    }

    private Mono<AuthResponse> getCachedToken() {
        return Mono.fromCallable(() -> {
            try {
                // 1. Экономная проверка существования ключа
                Boolean keyExists = redisTemplate.hasKey(TOKEN_KEY);
                if (Boolean.FALSE.equals(keyExists)) {
                    log.debug("💭 Токен не найден в Redis");
                    return null;
                }

                // 2. Получаем значение за одну операцию
                String cachedJson = (String) redisTemplate.opsForValue().get(TOKEN_KEY);
                if (cachedJson == null || cachedJson.trim().isEmpty()) {
                    log.warn("⚠️ Найден пустой токен в Redis, очищаю");
                    redisTemplate.delete(TOKEN_KEY);
                    return null;
                }

                // 3. Быстрый парсинг
                AuthResponse cachedResponse = objectMapper.readValue(cachedJson, AuthResponse.class);

                // 4. Быстрая валидация обязательных полей
                if (cachedResponse.getAccessToken() == null ||
                        cachedResponse.getAccessToken().trim().isEmpty()) {
                    log.warn("⚠️ Токен без access_token, очищаю");
                    redisTemplate.delete(TOKEN_KEY);
                    return null;
                }

                // 5. Проверка валидности (самая важная часть)
                if (!isTokenValid(cachedResponse)) {
                    log.debug("⌛ Токен невалиден или скоро истечет");
                    return null; // Не удаляем, пусть истечет по TTL
                }

                // 6. Логирование TTL только в DEBUG режиме (оптимизация)
                if (log.isDebugEnabled()) {
                    Long ttl = redisTemplate.getExpire(TOKEN_KEY, TimeUnit.SECONDS);
                    if (ttl != null && ttl > 0) {
                        log.debug("✅ Токен из Redis, TTL: {}с ({}м)", ttl, ttl / 60);
                    } else {
                        log.debug("✅ Токен из Redis");
                    }
                }

                return cachedResponse;

            } catch (JsonProcessingException e) {
                log.error("❌ Невалидный JSON в кеше, очищаю", e);
                redisTemplate.delete(TOKEN_KEY);
                return null;
            } catch (Exception e) {
                log.error("❌ Ошибка Redis", e);
                return null; // Не очищаем при неизвестных ошибках
            }
        });
    }

    private boolean isTokenValid(AuthResponse response) {
        if (response.getAccessToken() == null || response.getExpiryDate() == null) {
            return false;
        }

        try {
            Instant expiry = parseExpiryDate(response.getExpiryDate());
            Instant nowWithMargin = Instant.now().plus(MIN_TOKEN_VALIDITY);
            return expiry.isAfter(nowWithMargin);
        } catch (Exception e) {
            log.warn("⚠️ Не удалось проверить срок действия токена", e);
            return false;
        }
    }

    private Mono<AuthResponse> fetchAndCacheToken() {
        log.info("🔄 Получение нового токена из PrimeCord API");

        AuthRequest request = new AuthRequest(config.getUserName(), config.getPassword());

        return webClient.post()
                .uri("/api/Authenticate/CreateToken")
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        resp -> resp.bodyToMono(String.class)
                                .doOnNext(errorBody -> log.error("💥 Ошибка аутентификации: {}", errorBody))
                                .flatMap(msg -> Mono.error(new PcAuthException(msg)))
                )
                .onStatus(HttpStatusCode::is5xxServerError,
                        resp -> resp.bodyToMono(String.class)
                                .doOnNext(errorBody -> log.error("💥 Ошибка сервера: {}", errorBody))
                                .flatMap(msg -> Mono.error(new PcServiceUnavailableException(msg)))
                )
                .bodyToMono(AuthResponse.class)
                .doOnNext(response -> {
                    log.info("✅ Новый токен получен от PrimeCord");
                    cacheToken(response);
                })
                .doOnError(error -> {
                    log.error("❌ Критическая ошибка получения токена", error);
                    clearTokenCache(); // Очищаем кеш при ошибке
                });
    }

    private void cacheToken(AuthResponse response) {
        try {
            String json = objectMapper.writeValueAsString(response);
            Duration ttl = calculateTtl(response);

            redisTemplate.opsForValue().set(TOKEN_KEY, json, ttl);

            // Дополнительно сохраняем метаданные
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("cachedAt", Instant.now().toString());
            metadata.put("expiresAt", response.getExpiryDate());
            metadata.put("ttlSeconds", ttl.getSeconds());

            redisTemplate.opsForHash().putAll(TOKEN_INFO_KEY, metadata);
            redisTemplate.expire(TOKEN_INFO_KEY, ttl);

            log.info("✅ Токен закеширован в Redis на {} минут (до {})",
                    ttl.toMinutes(),
                    response.getExpiryDate());

        } catch (JsonProcessingException e) {
            log.error("❌ Ошибка сериализации токена для Redis", e);
        } catch (Exception e) {
            log.error("❌ Ошибка кеширования токена в Redis", e);
        }
    }

    private Duration calculateTtl(AuthResponse response) {
        try {
            Instant expiry = parseExpiryDate(response.getExpiryDate());
            Duration ttl = Duration.between(Instant.now(), expiry);

            // Вычитаем 1 минуту для безопасности
            if (ttl.toMinutes() > 1) {
                return ttl.minusMinutes(1);
            }

            log.warn("⚠️ Токен имеет очень короткий TTL: {} минут", ttl.toMinutes());
            return ttl;

        } catch (Exception e) {
            log.warn("⚠️ Не удалось рассчитать TTL из expiryDate, используем дефолтный: {} часов",
                    DEFAULT_TTL.toHours());
            return DEFAULT_TTL;
        }
    }

    private Instant parseExpiryDate(String expiryDate) {
        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            throw new IllegalArgumentException("expiryDate is null or empty");
        }

        try {
            return Instant.parse(expiryDate);
        } catch (DateTimeParseException e1) {
            try {
                return OffsetDateTime.parse(expiryDate).toInstant();
            } catch (DateTimeParseException e2) {
                throw new IllegalArgumentException("Unsupported date format: " + expiryDate);
            }
        }
    }

    @Override
    public Mono<AuthResponse> refreshToken() {
        log.info("🔄 Принудительное обновление токена");
        return clearTokenCache()
                .then(fetchAndCacheToken())
                .doOnSuccess(response ->
                        log.info("✅ Токен успешно обновлен и закеширован")
                );
    }

    @Override
    public Mono<TokenStatus> getTokenStatus() {
        return Mono.fromCallable(() -> {
            TokenStatus status = new TokenStatus();

            try {
                String cachedJson = (String) redisTemplate.opsForValue().get(TOKEN_KEY);
                boolean hasToken = cachedJson != null;

                status.setHasToken(hasToken);

                if (hasToken) {
                    AuthResponse response = objectMapper.readValue(cachedJson, AuthResponse.class);
                    status.setValid(isTokenValid(response));

                    if (response.getExpiryDate() != null) {
                        Instant expiresAt = parseExpiryDate(response.getExpiryDate());
                        status.setExpiresAt(expiresAt);
                        status.setSecondsUntilExpiry(Duration.between(Instant.now(), expiresAt).getSeconds());
                    }

                    Long ttl = redisTemplate.getExpire(TOKEN_KEY, TimeUnit.SECONDS);
                    status.setRedisTtlSeconds(ttl != null ? ttl : 0);
                }

            } catch (Exception e) {
                log.error("❌ Ошибка получения статуса токена", e);
                status.setHasToken(false);
                status.setValid(false);
            }

            return status;
        });
    }

    @Override
    public Mono<Void> clearTokenCache() {
        return Mono.fromRunnable(() -> {
            try {
                redisTemplate.delete(TOKEN_KEY);
                redisTemplate.delete(TOKEN_INFO_KEY);
                log.info("🧹 Кеш токена очищен из Redis");
            } catch (Exception e) {
                log.error("❌ Ошибка очистки кеша токена", e);
            }
        });
    }

    // Метод для получения информации о кеше (для мониторинга)
    @Override
    public Mono<Map<String, Object>> getCacheInfo() {
        return Mono.fromCallable(() -> {
            Map<String, Object> info = new HashMap<>();

            Long ttl = redisTemplate.getExpire(TOKEN_KEY, TimeUnit.SECONDS);
            Boolean exists = redisTemplate.hasKey(TOKEN_KEY);

            info.put("hasToken", exists);
            info.put("ttlSeconds", ttl);
            info.put("ttlMinutes", ttl != null ? ttl / 60 : null);
            info.put("key", TOKEN_KEY);
            info.put("timestamp", Instant.now().toString());

            if (Boolean.TRUE.equals(exists)) {
                try {
                    String json = (String) redisTemplate.opsForValue().get(TOKEN_KEY);
                    AuthResponse response = objectMapper.readValue(json, AuthResponse.class);

                    Map<String, Object> tokenInfo = new HashMap<>();
                    tokenInfo.put("accessTokenLength", response.getAccessToken() != null ?
                            response.getAccessToken().length() : 0);
                    tokenInfo.put("accessTokenPrefix", response.getAccessToken() != null ?
                            response.getAccessToken().substring(0, Math.min(20, response.getAccessToken().length())) : null);
                    tokenInfo.put("expiryDate", response.getExpiryDate());
                    tokenInfo.put("isJwt", response.getAccessToken() != null &&
                            response.getAccessToken().startsWith("eyJ"));

                    info.put("tokenDetails", tokenInfo);
                } catch (Exception e) {
                    info.put("tokenParseError", e.getMessage());
                }
            }

            return info;
        });
    }


}