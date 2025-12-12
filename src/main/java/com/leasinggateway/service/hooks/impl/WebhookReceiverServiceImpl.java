package com.leasinggateway.service.hooks.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leasinggateway.dto.hooks.PrimecordWebhookNotifyDTO;
import com.leasinggateway.dto.hooks.WebhookResponse;
import com.leasinggateway.enums.WebhookRecordType;
import com.leasinggateway.model.hooks.WebhookLog;
import com.leasinggateway.repository.hooks.WebhookLogRepository;
import com.leasinggateway.service.hooks.WebhookReceiverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import static com.leasinggateway.constant.Constant.HEX_ARRAY;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookReceiverServiceImpl implements WebhookReceiverService {

    private final WebhookLogRepository repository;
    private final ObjectMapper objectMapper;


    @Override
    public WebhookLog receivePrimecordWebhook(byte[] rawBody, String signature) throws Exception {

        // 1️⃣ Парсим уведомление
        PrimecordWebhookNotifyDTO dto =
                objectMapper.readValue(rawBody, PrimecordWebhookNotifyDTO.class);

        // 2️⃣ Получаем secret из БД (как у тебя и было)
        WebhookResponse webhook = loadWebhookConfig(dto);
        log.info("Полученный хук: {}", webhook);
        String secret = webhook.getSecret();

        // 3️⃣ Вычисляем подпись
        String calculated = calculateHmacSHA256Hex(rawBody, secret);

        log.info("X-Signature: {}", signature);
        log.info("Calculated: {}", calculated);

        if (!MessageDigest.isEqual(calculated.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8))) {
            throw new SecurityException("❌ Подпись вебхука невалидна!");
        }

        log.info("✅ Подпись валидна");

        // 4️⃣ Сохраняем вебхук
        WebhookLog logEntry = new WebhookLog();
        logEntry.setWebhookDataFromObject(dto);
        repository.save(logEntry);
        return logEntry;
    }

    private String calculateHmacSHA256Hex(byte[] message, String secret) throws Exception {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(key);

        byte[] hash = sha256_HMAC.doFinal(message);

        // Оптимизированный вариант с char array
        return bytesToHexOptimized(hash);
    }

    /**
     * Оптимизированная конвертация байтов в HEX
     */
    private String bytesToHexOptimized(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hexChars[i * 2] = HEX_ARRAY[v >>> 4];
            hexChars[i * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars).toLowerCase();
    }

    private WebhookResponse loadWebhookConfig(PrimecordWebhookNotifyDTO notify) throws IOException {
        WebhookLog webhookLogs = repository.findByRecordTypeAndHookType(WebhookRecordType.WEBHOOK_CONFIG.name(), notify.getHookType()).getFirst();
        String json = webhookLogs.getWebhookData();
        return objectMapper.readValue(json, WebhookResponse.class);
    }
}
