package com.leasinggateway.controller.token;

import com.leasinggateway.dto.token.AuthResponse;
import com.leasinggateway.dto.ResponseDTO;
import com.leasinggateway.dto.token.TokenStatus;
import com.leasinggateway.service.token.TokenStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = {
        "http://localhost:8080",
        "http://localhost:8081",
        "https://editor.swagger.io",
        "https://sternly-able-ringtail.cloudpub.ru/swagger-ui/index.html#",
        "https://sternly-able-ringtail.cloudpub.ru"
})
@Tag(
        name = "🔐 Аутентификация",
        description = """
        ### Управление аутентификацией и токенами доступа
        
        **Назначение:** Получение, обновление и управление JWT токенами для доступа к API PrimeCord.
        
        **Особенности:**
        - Автоматическое обновление токенов при истечении срока
        - Безопасное хранение учетных данных
        
        **Сценарии использования:**
        1. Первичное получение токена при запуске приложения
        2. Проверка срока действия текущего токена
        """
)
public class TokenStorageController {

//    - **Аутентификация** - получение и управление JWT токенами
    private final TokenStorageService tokenStorageService;

    // -----------------------------------------
    // 🔑 Получение токена
    // -----------------------------------------
    @PostMapping("/token")
    @Operation(
            summary = "Получить новый JWT токен",
            description = """
            Аутентификация в системе PrimeCord и получение токена доступа.
            
            **Процесс:**
            1. Отправляет логин и пароль в PrimeCord API
            2. Получает JWT токен с датой истечения
            3. Сохраняет токен для последующего использования
            
            **Требования:**
            - Логин и пароль должны быть предварительно зарегистрированы в PrimeCord
            - Учетные данные хранятся в конфигурации приложения
            
            **Ответ:**
            - `access_token` - JWT токен для авторизации запросов
            - `expiry_date` - дата истечения токена (UTC)
            """
    )
    public Mono<ResponseEntity<ResponseDTO<AuthResponse>>> createToken() {
        log.info("🔄 Запрос на создание токена PrimeCord");

        return tokenStorageService.getValidToken()
                .map(token -> {
                    log.info("✅ Токен успешно получен");
                    return ResponseEntity.ok(ResponseDTO.success(token, "Токен успешно получен"));
                });
    }

    // -----------------------------------------
    // 📊 Статус токена
    // -----------------------------------------
    @GetMapping("/status")
    @Operation(
            summary = "Получить статус текущего токена",
            description = """
            Возвращает информацию о текущем состоянии кешированного токена.
            
            **Информация в ответе:**
            - Наличие токена в кеше
            - Валидность токена (не истек ли срок действия)
            - Дата и время истечения срока действия (UTC)
            - Оставшееся время действия в секундах
            
            **Использование:**
            - Мониторинг состояния аутентификации
            - Отладка проблем с токенами
            - Автоматическое тестирование
            
            **Примечание:**
            - Метод проверяет только локальный кеш
            - Не выполняет запросов к внешнему API
            """
    )
    public Mono<TokenStatus> getTokenStatus() {
        return tokenStorageService.getTokenStatus();
    }

    // -----------------------------------------
    // 🔄 Принудительное обновление токена
    // -----------------------------------------
    @PostMapping("/refresh")
    @Operation(
            summary = "Принудительно обновить токен",
            description = """
            Принудительное обновление JWT токена в обход кеша.
            
            **Процесс:**
            1. Очищает текущий кешированный токен (если есть)
            2. Выполняет запрос аутентификации к PrimeCord API
            3. Получает и кеширует новый токен
            
            **Использование:**
            - При подозрении на компрометацию токена
            - Для тестирования новых учетных данных
            - При изменении прав доступа в PrimeCord
            - После ошибок авторизации в других запросах
            
            **Внимание:**
            - Метод всегда выполняет запрос к внешнему API
            - Может быть использован для нагрузочного тестирования
            - Не рекомендуется для частого использования в production
            """
    )
    public Mono<Map<String, String>> refreshToken() {
        return tokenStorageService.refreshToken()
                .map(token -> Map.of(
                        "status", "success",
                        "message", "Token refreshed successfully"
                ));
    }

    @GetMapping("/cache/info")
    @Operation(
            summary = "Получить информацию о кэше токена"
    )
    public Mono<Map<String, Object>> getCacheInfo() {
        return tokenStorageService.getCacheInfo();
    }
}
