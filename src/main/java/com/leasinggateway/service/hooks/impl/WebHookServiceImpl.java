package com.leasinggateway.service.hooks.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leasinggateway.dto.hooks.CreateWebhookRequest;
import com.leasinggateway.dto.hooks.WebhookItem;
import com.leasinggateway.dto.hooks.WebhookResponse;
import com.leasinggateway.enums.WebhookRecordType;
import com.leasinggateway.exception.UnauthorizedException;
import com.leasinggateway.model.hooks.WebhookLog;
import com.leasinggateway.repository.hooks.WebhookLogRepository;
import com.leasinggateway.service.token.TokenStorageService;
import com.leasinggateway.service.hooks.WebHookService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

import static com.leasinggateway.constant.Constant.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class WebHookServiceImpl implements WebHookService {

    private final WebClient webClient;
    private final TokenStorageService tokenService;
    private final ObjectMapper objectMapper;

    private final WebhookLogRepository  webhookLogRepository;

    /**
     * Создание вебхука
     * POST <a href="https://tech.primecord.ru/lcmc/test/api/Webhook/Create">...</a>
     */
    @Override
    @Transactional
    public Mono<WebhookResponse> createWebhook(CreateWebhookRequest webhookRequest) {
        log.info("🟢 Начало создания вебхука: url={}, hookType={}",
                webhookRequest.getUrl(), webhookRequest.getHookType());

        return tokenService.getValidToken()
                .flatMap(token -> {
                    log.info("✅ Токен получен (первые 20 символов): {}...",
                            token.getAccessToken().substring(0, Math.min(20, token.getAccessToken().length())));

                    // Логируем тело запроса
                    try {
                        String requestBody = objectMapper.writeValueAsString(webhookRequest);
                        log.info("📤 Тело запроса: {}", requestBody);
                    } catch (Exception e) {
                        log.warn("Не удалось сериализовать запрос", e);
                    }

                    return webClient.post()
                            .uri(CREATE_WEBHOOK_URL)
                            .header("Authorization", "Bearer " + token.getAccessToken())
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                            .bodyValue(webhookRequest)
                            .retrieve()
                            .onStatus(HttpStatusCode::isError, response -> {
                                log.error("❌ Ошибка от Primecord: {}", response.statusCode());
                                return response.bodyToMono(String.class)
                                        .flatMap(errorBody -> {
                                            log.error("Тело ошибки: {}", errorBody);
                                            return Mono.error(new RuntimeException(
                                                    "Primecord error " + response.statusCode() + ": " + errorBody
                                            ));
                                        });
                            })
                            .bodyToMono(WebhookResponse.class)
                            .flatMap(webhookResponse ->
                                saveWebhookToDatabase(webhookResponse)
                                        .thenReturn(webhookResponse)
                            );
                })
                .doOnSuccess(response -> log.info("🎉 Вебхук успешно создан: {}", response))
                .doOnError(error -> log.error("❌ Ошибка при создании вебхука", error))
                .doOnSubscribe(subscription -> log.info("🔄 Начинаем выполнение запроса..."));
    }

    /**
     * Сохранить вебхук в базу данных (блокирующая операция)
     */
    private Mono<WebhookLog> saveWebhookToDatabase(WebhookResponse webhookResponse) {
        return Mono.fromCallable(() -> {
            try {
                WebhookLog webhookLog = new WebhookLog();
                webhookLog.setWebhookDataFromObject(webhookResponse);
                webhookLog.setRecordType(WebhookRecordType.WEBHOOK_CONFIG);

                WebhookLog saved = webhookLogRepository.save(webhookLog);
                log.info("💾 Вебхук сохранен в базу. ID: {}, PrimeCord ID: {}",
                        saved.getId(), webhookResponse.getId());

                return saved;
            } catch (Exception e) {
                log.error("❌ Ошибка сохранения вебхука в базу", e);
                throw new RuntimeException("Failed to save webhook to database", e);
            }
        }).subscribeOn(Schedulers.boundedElastic()); // Выполняем в отдельном потоке для блокирующих операций
    }

    /**
     * Удаление вебхука по типу
     * DELETE <a href="https://tech.primecord.ru/lcmc/test/api/Webhook/Delete?hook_type=new_request">...</a>
     */
    @Override
    public Mono<String> deleteWebhook(String hookType) {
        log.info("🟢 Начало удаления вебхука типа: {}", hookType);

        return tokenService.getValidToken()
                .flatMap(token -> {
                    log.info("✅ Токен получен для удаления (первые 20 символов): {}...",
                            token.getAccessToken().substring(0, Math.min(20, token.getAccessToken().length())));

                    // Формируем URL с query параметром
                    UriComponents uri = UriComponentsBuilder.fromHttpUrl(DELETE_WEBHOOK_URL)
                            .queryParam("hook_type", hookType)
                            .build();

                    log.info("🗑 URL для удаления: {}", uri.toUriString());

                    return webClient.delete()
                            .uri(uri.toUri())
                            .header("Authorization", "Bearer " + token.getAccessToken())
                            .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                            .retrieve()
                            .onStatus(HttpStatusCode::isError, response ->
                                    response.bodyToMono(String.class)
                                            .flatMap(errorBody -> {
                                                log.error("❌ Ошибка от Primecord при удалении: {}", response.statusCode());
                                                log.error("Тело ошибки при удалении: {}", errorBody);

                                                // Блокирующее удаление JPA в boundedElastic
                                                return Mono.fromRunnable(() -> deleteWebhookConfigSync(hookType))
                                                        .subscribeOn(Schedulers.boundedElastic())
                                                        .then(Mono.error(new RuntimeException(
                                                                "Primecord delete error " + response.statusCode() + ": " + errorBody
                                                        )));
                                            })
                            )
                            .bodyToMono(String.class)
                            .doOnSuccess(response -> {
                                log.info("🗑 Вебхук успешно удален на PrimeCord: {}", response);

                                // Локальное удаление JPA в блокирующем контексте
                                Mono.fromRunnable(() -> deleteWebhookConfigSync(hookType))
                                        .subscribeOn(Schedulers.boundedElastic())
                                        .subscribe();
                            });
                })
                .doOnError(error -> log.error("❌ Ошибка при удалении вебхука", error))
                .doOnSubscribe(subscription -> log.info("🔄 Начинаем выполнение запроса на удаление..."));
    }

    private void deleteWebhookConfigSync(String hookType) {
        WebhookLog existing = webhookLogRepository
                .findByRecordTypeAndHookType(WebhookRecordType.WEBHOOK_CONFIG.name(), hookType).getFirst();

        if (existing != null) {
            webhookLogRepository.deleteById(existing.getId());
            log.info("🗑 Запись вебхука удалена локально");
        } else {
            log.info("ℹ️ Локальная запись вебхука для удаления не найдена");
        }
    }

    /**
     * Получение списка всех вебхуков
     * GET <a href="https://tech.primecord.ru/lcmc/test/api/Webhook/Get">...</a>
     * <p>
     * Возвращает массив объектов:
     * [
     *   {
     *     "id": "string",
     *     "hook_type": "string",
     *     "url": "string",
     *     "status": "enable|error",
     *     "errors": ["string"]
     *   }
     * ]
     */
    @Override
    public Mono<List<WebhookItem>> getWebhooks() {
        log.info("🟢 Получение списка вебхуков");

        return tokenService.getValidToken()
                .flatMap(token -> {
                    log.info("✅ Токен получен для получения списка (первые 20 символов): {}...",
                            token.getAccessToken().substring(0, Math.min(20, token.getAccessToken().length())));

                    log.info("📋 URL для получения вебхуков: {}", GET_WEBHOOKS_URL);

                    return webClient.get()
                            .uri(GET_WEBHOOKS_URL)
                            .header("Authorization", "Bearer " + token.getAccessToken())
                            .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                            .retrieve()
                            .onStatus(HttpStatusCode::isError, response -> {
                                log.error("❌ Ошибка от Primecord при получении вебхуков: {}", response.statusCode());
                                return response.bodyToMono(String.class)
                                        .flatMap(errorBody -> {
                                            log.error("Тело ошибки при получении вебхуков: {}", errorBody);

                                            // Обработка 401 ошибки
                                            if (response.statusCode() == HttpStatus.UNAUTHORIZED) {
                                                return Mono.error(new UnauthorizedException(
                                                        "Invalid user token: " + errorBody
                                                ));
                                            }

                                            return Mono.error(new RuntimeException(
                                                    "Primecord get webhooks error " + response.statusCode() + ": " + errorBody
                                            ));
                                        });
                            })
                            .bodyToMono(new ParameterizedTypeReference<List<WebhookItem>>() {})
                            .doOnNext(webhooks ->
                                    log.info("📊 Получено {} вебхуков", webhooks != null ? webhooks.size() : 0));
                })
                .doOnSuccess(webhooks -> {
                    if (webhooks != null && !webhooks.isEmpty()) {
                        log.info("✅ Список вебхуков успешно получен:");
                        webhooks.forEach(webhook ->
                                log.info("   - ID: {}, Тип: {}, URL: {}, Статус: {}",
                                        webhook.getId(), webhook.getHookType(),
                                        webhook.getUrl(), webhook.getStatus()));
                    } else {
                        log.info("ℹ️  Нет зарегистрированных вебхуков");
                    }
                })
                .doOnError(error -> {
                    if (error instanceof UnauthorizedException) {
                        log.error("🔐 Ошибка авторизации при получении вебхуков: {}", error.getMessage());
                    } else {
                        log.error("❌ Ошибка при получении вебхуков", error);
                    }
                })
                .doOnSubscribe(subscription -> log.info("🔄 Начинаем выполнение запроса на получение вебхуков..."));
    }

}
