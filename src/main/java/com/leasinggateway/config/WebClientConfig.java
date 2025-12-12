package com.leasinggateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient primeCordWebClient(PCConfig pcConfig) {
        return WebClient.builder()
                .baseUrl(pcConfig.getUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("User-Agent", "LeasingGateway/1.0")
                .filter(logRequest())      // Логируем запрос
                .filter(logResponse())     // Логируем ответ
                .filter(errorHandler())    // Глобальная обработка ошибок
                .build();
    }

    /** 🔍 Логирование входящих запросов */
    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(req -> {
            log.info("➡️  {} {}", req.method(), req.url());
            return Mono.just(req);
        });
    }

    /** 🔍 Логирование ответов */
    private ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(res -> {
            HttpStatusCode status = res.statusCode();
            log.info("⬅️  Ответ {}", status);
            return Mono.just(res);
        });
    }

    /** 🔥 Глобальная обработка сетевых ошибок */
    private ExchangeFilterFunction errorHandler() {
        return ExchangeFilterFunction.ofResponseProcessor(response -> {
            if (response.statusCode().is5xxServerError()) {
                log.error("🔴 PrimeCord ошибка 5xx: {}", response.statusCode());
            } else if (response.statusCode().is4xxClientError()) {
                log.warn("🟡 PrimeCord ошибка 4xx: {}", response.statusCode());
            }
            return Mono.just(response);
        });
    }
}
