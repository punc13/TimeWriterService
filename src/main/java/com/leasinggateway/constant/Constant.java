package com.leasinggateway.constant;

import java.time.Duration;

public class Constant {

    // Ключи для Redis
    public static final String TOKEN_KEY = "leasing:primecord:token";
    public static final String TOKEN_INFO_KEY = "leasing:primecord:token:info";
    public static final Duration DEFAULT_TTL = Duration.ofHours(23);
    public static final Duration MIN_TOKEN_VALIDITY = Duration.ofMinutes(1);

    // Сообщения для логов
    public static final String SUBSCRIBE_LOG = "🔄 Подписка на Mono создана";
    public static final String SUCCESS_WORK_LOG = "✅ Контроллер завершил успешно";
    public static final String ERROR_WORK_LOG = "❌ Контроллер завершил с ошибкой";

    //URL`ы для создания вебхуков
    public static final String CREATE_WEBHOOK_URL = "https://tech.primecord.ru/lcmc/test/api/Webhook/Create";

    public static final String DELETE_WEBHOOK_URL = "https://tech.primecord.ru/lcmc/test/api/Webhook/Delete";

    public static final String GET_WEBHOOKS_URL = "https://tech.primecord.ru/lcmc/test/api/Webhook/Get";

    // Константа для быстрой конвертации в HEX
    public static final char[] HEX_ARRAY = "0123456789ABCDEF".toCharArray();

}
