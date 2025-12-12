package com.leasinggateway.enums;

public enum WebhookRecordType {

    /**
     * Запись о создании/настройке вебхука в PrimeCord
     * Пример: {"id": "123", "hook_type": "new_request", "url": "...", "status": "enable", "secret": "***"}
     */
    WEBHOOK_CONFIG,

    /**
     * Уведомление от PrimeCord о событии
     * Пример: {"request_id": "REQ-2025-001234", "status": "new", "hook_type": "new_request", "event_time": "..."}
     */
    NOTIFICATION
}
