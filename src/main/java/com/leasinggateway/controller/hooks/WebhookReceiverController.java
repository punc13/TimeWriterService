package com.leasinggateway.controller.hooks;

import com.leasinggateway.model.hooks.WebhookLog;
import com.leasinggateway.service.hooks.WebhookReceiverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@CrossOrigin(origins = {
        "http://localhost:8080",
        "http://localhost:8081",
        "https://editor.swagger.io",
        "https://sternly-able-ringtail.cloudpub.ru"
})
@RequestMapping("/api/webhooks/receiver")
@RequiredArgsConstructor
@Tag(
        name = "📩 Приём вебхуков от PrimeCord",
        description = """
        Эндпоинты для получения входящих уведомлений (webhook) от платформы PrimeCord.
       \s
        Каждый вебхук подписывается с помощью HMAC-SHA256.
        Сервер обязан проверить заголовок X-Signature и сравнить его с вычисленной подписью.
       \s
        Особенности:
        - Принимается только необработанное тело запроса (rawBody)
        - Подпись передаётся в заголовке X-Signature
        - Формат подписи — Base64(HMAC_SHA256(secret, rawBody))
        - Секрет для вычисления подписи определяется по hook_type
        - Вебхук сохраняется в базе только после успешной валидации
       \s"""
)
public class WebhookReceiverController {

    private final WebhookReceiverService webhookReceiverService;

    // -----------------------------------------
    // 📥 Приём webhook уведомлений
    // -----------------------------------------
    @PostMapping("/primecord")
    @Operation(
            summary = "Принять вебхук от PrimeCord",
            description = """
            Принимает входящее уведомление от PrimeCord в формате JSON.
            
            Механизм безопасности:
            1. Сервис получает тело запроса в виде raw-байтов
            2. Извлекает заголовок X-Signature
            3. На основе hook_type подбирает secret из локальной БД
            4. Вычисляет подпись: Base64(HMAC_SHA256(secret, rawBody))
            5. Сравнивает вычисленную подпись с заголовком X-Signature
            
            Только при успешной проверке webhook сохраняется в базе.
            
            Возвращает сохранённый WebhookLog.
            """
    )
    public ResponseEntity<WebhookLog> receivePrimeCordWebhook(
           HttpServletRequest request,
            @RequestHeader("X-Signature") String signature
    ) throws Exception {

        log.info("📥 ВЕБХУК ОТ PRIMECORD ПОЛУЧЕН");

        byte[] rawBody = request.getInputStream().readAllBytes();

        return ResponseEntity.ok(
                webhookReceiverService.receivePrimecordWebhook(rawBody, signature)
        );
    }
}
