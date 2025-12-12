package com.leasinggateway.controller.hooks;

import com.leasinggateway.dto.hooks.CreateWebhookRequest;
import com.leasinggateway.dto.hooks.WebhookItem;
import com.leasinggateway.dto.hooks.WebhookResponse;
import com.leasinggateway.service.hooks.WebHookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.leasinggateway.constant.Constant.*;

@Slf4j
@RestController
@CrossOrigin(origins = {
        "http://localhost:8080",
        "http://localhost:8081",
        "https://editor.swagger.io",
        "https://sternly-able-ringtail.cloudpub.ru"
})
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
@Tag(
        name = "🌐 Управление вебхуками",
        description = """
        ### Вебхуки для интеграции с PrimeCord
        
        **Назначение:** Создание, удаление и управление вебхуками для получения уведомлений от PrimeCord.
        
        **Что такое вебхук?**
        Вебхук - это механизм, позволяющий PrimeCord отправлять HTTP запросы на указанный URL при наступлении определенных событий.
        
        **Поддерживаемые типы событий:**
        - `new_request` - новый запрос на расчет коммерческого предложения
        - `schedule_status_change` - изменение статуса графика
        
        **Особенности работы:**
        - Для каждого типа события можно настроить отдельный вебхук
        - Вебхуки имеют статусы: `enable` (активен), `error` (ошибка)
        - При ошибках доставки сохраняются сообщения об ошибках
        - Автоматическая авторизация через JWT токен
        
        **Сценарии использования:**
        1. Настройка уведомлений о новых заявках
        2. Получение данных о созданных договорах
        3. Мониторинг изменений статусов
        4. Отладка проблем с доставкой уведомлений
        """
)
public class WebhookController {
    private final WebHookService webHookService;

    // -----------------------------------------
    // 🆕 Создание вебхука
    // -----------------------------------------
    @PostMapping("/create")
    @Operation(
            summary = "Создать новый вебхук",
            description = """
            Регистрация нового вебхука для получения уведомлений от PrimeCord.
            
            **Процесс:**
            1. Проверяет наличие актуального токена доступа
            2. Отправляет запрос в PrimeCord API
            3. Сохраняет конфигурацию вебхука на стороне PrimeCord
            
            **Требования к URL:**
            - Должен быть публично доступен из интернета
            - Должен принимать POST запросы в формате JSON
            - Должен возвращать 200 OK при успешной обработке
            """
    )
    public Mono<WebhookResponse> createWebhook(@Valid @RequestBody CreateWebhookRequest createWebhookRequest) {
        log.info("🎯 Контроллер /api/webhook/create вызван");
        log.info("📝 Данные запроса: url={}, hookType={}",
                createWebhookRequest.getUrl(), createWebhookRequest.getHookType());

        return webHookService.createWebhook(createWebhookRequest)
                .doOnSubscribe(s -> log.info(SUBSCRIBE_LOG))
                .doOnSuccess(r -> log.info(SUCCESS_WORK_LOG))
                .doOnError(e -> log.error(ERROR_WORK_LOG, e));
    }

    // -----------------------------------------
    // 📋 Получение всех вебхуков
    // -----------------------------------------
    @PostMapping("/getAll")
    @Operation(
            summary = "Получить список всех вебхуков",
            description = """
            Получение полного списка зарегистрированных вебхуков с их статусами.
            
            **Процесс:**
            1. Проверяет наличие актуального токена доступа
            2. Отправляет GET запрос в PrimeCord API
            3. Возвращает массив вебхуков с детальной информацией
            
            **Структура ответа:**
            - `id` - уникальный идентификатор вебхука
            - `hook_type` - тип события
            - `url` - URL для отправки уведомлений
            - `status` - текущий статус (`enable` или `error`)
            - `errors` - массив ошибок доставки (только для статуса `error`)
            """
    )
    public Mono<List<WebhookItem>> getAllWebhooks() {
        return webHookService.getWebhooks()
                .doOnSubscribe(s -> log.info(SUBSCRIBE_LOG))
                .doOnSuccess(r -> log.info(SUCCESS_WORK_LOG))
                .doOnError(e -> log.error(ERROR_WORK_LOG, e));
    }

    // -----------------------------------------
    // 🗑️ Удаление вебхука
    // -----------------------------------------
    @PostMapping("/delete")
    @Operation(
            summary = "Удалить вебхук по типу",
            description = """
            Удаление зарегистрированного вебхука по типу события.
            
            **Важно:** Удаляет ВСЕ вебхуки указанного типа!
            
            **Процесс:**
            1. Проверяет наличие актуального токена доступа
            2. Отправляет DELETE запрос в PrimeCord API
            3. Удаляет конфигурацию вебхука на стороне PrimeCord
            """
    )
    public Mono<String> deleteWebhook(@RequestParam String hookType) {
        return webHookService.deleteWebhook(hookType)
                .doOnSubscribe(s -> log.info(SUBSCRIBE_LOG))
                .doOnSuccess(r -> log.info(SUCCESS_WORK_LOG))
                .doOnError(e -> log.error(ERROR_WORK_LOG, e));
    }
}
