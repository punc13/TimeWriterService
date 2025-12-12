package com.leasinggateway.service.primecord.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.leasinggateway.dto.ResponseDTO;
import com.leasinggateway.dto.hooks.PrimecordWebhookNotifyDTO;
import com.leasinggateway.dto.primecord.FinancingRequestDTO;
import com.leasinggateway.dto.primecord.ScheduleRequestDTO;
import com.leasinggateway.dto.primecord.ScheduleResponseDTO;
import com.leasinggateway.dto.primecord.ScheduleStatusResponseDTO;
import com.leasinggateway.dto.token.AuthResponse;
import com.leasinggateway.enums.WebhookRecordType;
import com.leasinggateway.exception.PcAuthException;
import com.leasinggateway.exception.PcServiceUnavailableException;
import com.leasinggateway.model.hooks.WebhookLog;
import com.leasinggateway.model.primecord.FinancingRequest;
import com.leasinggateway.repository.hooks.WebhookLogRepository;
import com.leasinggateway.repository.primecord.FinancingRequestRepository;
import com.leasinggateway.service.primecord.FinancingRequestService;
import com.leasinggateway.service.token.TokenStorageService;
import com.leasinggateway.service.primecord.PrimeCordApiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.fasterxml.jackson.databind.type.LogicalType.Collection;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrimeCordApiServiceImpl implements PrimeCordApiService {
    private final WebClient primeCordWebClient;
    private final Duration pcTimeout;
    private final Retry pcRetryPolicy;
    private final TokenStorageService tokenStorageService;
    private final WebhookLogRepository logRepository;
    private final ObjectMapper objectMapper;
    private final FinancingRequestRepository financingRequestRepository;

    /**
     * 🔍 Получить список запросов на расчет КП
     */
    public Mono<List<FinancingRequest>> getLeaseRequests() {

        List<String> requestIds = getRequestIdsFromWebhookData();

        return tokenStorageService.getValidToken()
                .flatMap(token ->
                        Flux.fromIterable(requestIds)
                                .concatMap(requestId -> fetchFinancingRequest(token, requestId))
                                .collectList()
                                .timeout(pcTimeout)
                                .retryWhen(pcRetryPolicy)
                                .flatMap(this::saveFinancingRequests)
                )
                .doOnSuccess(requests ->
                        log.info("✅ Получено {} запросов от PrimeCord", requests.size()))
                .doOnError(error ->
                        log.error("💥 Ошибка при получении запросов: {}", error.getMessage()));
    }

    private Flux<FinancingRequest> fetchFinancingRequest(AuthResponse token, String requestId) {

        return primeCordWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/Requests/Get")
                        .queryParam("request_id", requestId)
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.getAccessToken())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(HttpStatusCode::is5xxServerError,
                        resp -> handle5xxError(resp, "Ошибка при получении запросов"))
                .onStatus(HttpStatusCode::is4xxClientError,
                        resp -> handle4xxError(resp, "Ошибка авторизации при получении запросов"))
                .toEntity(String.class)
                .doOnSuccess(resp -> logResponse(requestId, resp))
                .flatMapMany(resp -> parseResponse(resp.getBody(), requestId));
    }

    private void logResponse(String requestId, ResponseEntity<String> response) {
        log.debug("✅ Ответ для request_id {}: статус {}, тип контента: {}",
                requestId, response.getStatusCode(), response.getHeaders().getContentType());

        if (log.isTraceEnabled()) {
            log.trace("Тело ответа: {}", response.getBody());
        }
    }

    private Flux<FinancingRequest> parseResponse(String body, String requestId) {
        if (body == null || body.isEmpty()) {
            log.warn("Пустой ответ для request_id {}", requestId);
            return Flux.empty();
        }

        try {
            List<FinancingRequest> requests = parseFinancingRequests(body);
            postProcessRequests(body, requests);

            log.debug("Распарсено {} записей для request_id {}", requests.size(), requestId);
            return Flux.fromIterable(requests);

        } catch (Exception e) {
            log.error("Ошибка парсинга JSON для request_id {}: {}", requestId, e.getMessage());
            return Flux.error(new RuntimeException("Не удалось распарсить ответ от PrimeCord", e));
        }
    }

    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .registerModule(new JavaTimeModule());

    private List<FinancingRequest> parseFinancingRequests(String body) throws Exception {
        return mapper.readValue(
                body,
                mapper.getTypeFactory().constructCollectionType(List.class, FinancingRequest.class)
        );
    }

    private void postProcessRequests(String body, List<FinancingRequest> requests) {
        for (FinancingRequest request : requests) {

            // Если не установился primecordId — достаём руками
            if (request.getPrimecordId() == null) {
                try {
                    JsonNode root = mapper.readTree(body);
                    if (root.isArray() && !root.isEmpty()) {
                        String id = root.get(0).get("id").asText();
                        request.setPrimecordId(id);
                        log.debug("primecordId восстановлен вручную: {}", id);
                    }
                } catch (Exception e) {
                    log.error("Не удалось вручную извлечь primecordId", e);
                }
            }

            // Проставляем обратные ссылки в specifications
            if (request.getSpecifications() != null) {
                request.getSpecifications().forEach(spec -> spec.setFinancingRequest(request));
            }
        }
    }

    private List<String> getRequestIdsFromWebhookData() {
        return  logRepository.findByRecordTypeAndHookType(WebhookRecordType.NOTIFICATION.name(), "new_request")
                .stream()
                .map(hookLog -> {
                    try {

                        String data = hookLog.getWebhookData();
                        PrimecordWebhookNotifyDTO dto;

                        if (data != null) {
                            dto = objectMapper.readValue(data, PrimecordWebhookNotifyDTO.class);
                        } else {
                            log.warn("Unknown data type: {}", "null");
                            return null;
                        }

                        if (financingRequestRepository.existsByPrimecordId(dto.getRequestId())) {
                            log.debug("Запрос {} уже обработан, пропускаем", dto.getRequestId());
                            return null;
                        }

                        return dto.getRequestId();

                    } catch (Exception e) {
                        log.warn("Failed to parse webhook data for log {}: {}",
                                hookLog.getId(), e.getMessage());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .filter(id -> !id.isBlank())
                .toList();
    }

    private Mono<List<FinancingRequest>> saveFinancingRequests(List<FinancingRequest> requests) {
        if (requests.isEmpty()) {
            return Mono.just(requests);
        }

        log.debug("💾 Сохраняем {} записей в БД", requests.size());

        try {
            List<FinancingRequest> saved = financingRequestRepository.saveAll(requests);
            log.info("✅ Успешно сохранено {} записей", saved.size());
            return Mono.just(saved);
        } catch (Exception e) {
            log.error("❌ Ошибка при сохранении: {}", e.getMessage());
            return Mono.error(e);
        }
    }

    /**
     * 📝 Отправить коммерческое предложение (график платежей)
     */
    public Mono<ScheduleResponseDTO> submitSchedule(ScheduleRequestDTO scheduleRequest) {
        return tokenStorageService.getValidToken()
                .flatMap(token ->
                        primeCordWebClient.post()
                                .uri("/api/Schedule/Add")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .bodyValue(scheduleRequest)
                                .retrieve()
                                .onStatus(HttpStatusCode::is5xxServerError,
                                        resp -> handle5xxError(resp, "Ошибка при отправке графика"))
                                .onStatus(HttpStatusCode::is4xxClientError,
                                        resp -> handle4xxError(resp, "Ошибка при отправке графика"))
                                .bodyToMono(ScheduleResponseDTO.class)
                                .timeout(pcTimeout)
                                .retryWhen(pcRetryPolicy)
                                .doOnSuccess(response -> {
                                    if (response.getResult() == 1) {
                                        log.info("✅ График успешно отправлен для requestId: {}",
                                                scheduleRequest.getRequestId());
                                    } else {
                                        log.warn("⚠️ Ошибка при отправке графика: {} - {}",
                                                response.getResult(), response.getResultDescription());
                                    }
                                })
                                .doOnError(error ->
                                        log.error("💥 Ошибка при отправке графика: {}", error.getMessage()))
                );
    }

    /**
     * 📊 Получить статус графика по requestId
     */
    public Mono<ScheduleStatusResponseDTO> getScheduleStatus(String requestId) {
        return tokenStorageService.getValidToken()
                .flatMap(token ->
                        primeCordWebClient.get()
                                .uri(uriBuilder -> uriBuilder
                                        .path("/api/Schedule/Get")
                                        .queryParam("request_id", requestId)
                                        .build())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .retrieve()
                                .onStatus(HttpStatusCode::is5xxServerError,
                                        resp -> handle5xxError(resp, "Ошибка при получении статуса графика"))
                                .onStatus(HttpStatusCode::is4xxClientError,
                                        resp -> handle4xxError(resp, "Ошибка при получении статуса графика"))
                                .bodyToMono(ScheduleStatusResponseDTO.class)
                                .timeout(pcTimeout)
                                .retryWhen(pcRetryPolicy)
                                .doOnSuccess(response ->
                                        log.info("✅ Получен статус графика для requestId: {} - статус: {}",
                                                requestId, response.getStatus()))
                                .doOnError(error ->
                                        log.error("💥 Ошибка при получении статуса графика: {}", error.getMessage()))
                );
    }

    private Mono<? extends Throwable> handle5xxError(
            org.springframework.web.reactive.function.client.ClientResponse response,
            String message) {
        return response.bodyToMono(String.class)
                .defaultIfEmpty("5xx ошибка от PrimeCord")
                .flatMap(body -> {
                    log.error("🔴 {}: {}", message, body);
                    return Mono.error(new PcServiceUnavailableException(body));
                });
    }

    private Mono<? extends Throwable> handle4xxError(
            org.springframework.web.reactive.function.client.ClientResponse response,
            String message) {
        return response.bodyToMono(String.class)
                .defaultIfEmpty("4xx ошибка от PrimeCord")
                .flatMap(body -> {
                    log.warn("🟡 {}: {}", message, body);
                    return Mono.error(new PcAuthException(body));
                });
    }
}
