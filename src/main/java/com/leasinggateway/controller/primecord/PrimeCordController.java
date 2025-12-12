package com.leasinggateway.controller.primecord;

import com.leasinggateway.dto.*;
import com.leasinggateway.dto.primecord.ScheduleRequestDTO;
import com.leasinggateway.dto.primecord.ScheduleResponseDTO;
import com.leasinggateway.dto.primecord.ScheduleStatusResponseDTO;
import com.leasinggateway.model.primecord.FinancingRequest;
import com.leasinggateway.service.primecord.PrimeCordApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/api/primecord")
@CrossOrigin(origins = {
        "http://localhost:8080",
        "http://localhost:8081",
        "https://editor.swagger.io",
        "https://sternly-able-ringtail.cloudpub.ru/swagger-ui/index.html#",
        "https://sternly-able-ringtail.cloudpub.ru"
})
@RequiredArgsConstructor
@Tag(   name = "🏢 PrimeCord Business API",
        description = """
        ### Бизнес-логика интеграции с платформой PrimeCord
        
        **Назначение:** Обработка лизинговых операций - получение заявок, формирование предложений, отслеживание статусов.
        
        **Требования:**
        - Для всех запросов требуется валидный JWT токен
        - Токен автоматически обновляется при истечении срока(В разработке)
        - Все запросы идут через централизованный сервис с обработкой ошибок
        
        **Бизнес-процессы:**
        1. Получение новых заявок на лизинг
        2. Формирование и передача коммерческих предложений
        3. Получение статуса графиков
        """
)
public class PrimeCordController {

    private final PrimeCordApiService primeCordApiService;


    // -----------------------------------------
    // 📋 Запросы на лизинг
    // -----------------------------------------
    @GetMapping("/requests")
    @Operation(
            summary = "Получить список заявок на финансирование",
            description = """
            Возвращает список активных запросов на расчет коммерческого предложения от PrimeCord.
            
            **Структура запроса:**
            - Спецификация техники (марка, модель, категория, стоимость)
            - Информация о поставщике (ИНН)
            - Условия финансирования (аванс %, срок, тип графика)
            - Данные лизингополучателя (ИНН, тип, выручка)
            
            **Бизнес-логика:**
            - Автоматически обновляет токен при необходимости
            - Обрабатывает сетевые ошибки с retry
            - Логирует все полученные заявки
            
            **Использование:** Для формирования пула задач для менеджеров.
            """
    )
    public Mono<ResponseEntity<ResponseDTO<List<FinancingRequest>>>> getFinancingRequests() {
        log.info("📋 Запрос списка запросов на лизинг");
        return primeCordApiService.getLeaseRequests()
                .map(requests -> ResponseEntity.ok(ResponseDTO.success(
                        requests,
                        String.format("Получено %d запросов", requests.size())
                )))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ResponseDTO.error(null, "Ошибка при получении запросов: " + e.getMessage()))));
    }

    // -----------------------------------------
    // 📊 Графики платежей
    // -----------------------------------------
    @PostMapping("/schedules")
    @Operation(
            summary = "Отправить коммерческое предложение",
            description = """
            Отправляет коммерческое предложение в ответ на заявку.
            
            **Структура предложения:**
            - Основные параметры (аванс, срок, тип графика)
            - Детальный график платежей
            - Выкупная стоимость
            - Комиссии и дополнительные услуги
            - Контактные данные менеджера
            
            **Бизнес-правила:**
            - Можно отправить несколько вариантов графика на одну заявку
            - Валидация всех обязательных полей
            - Проверка корректности сумм и процентов
            
            **Ответ PrimeCord:**
            - `result=1` - предложение успешно принято
            - Другие значения - ошибка с описанием
            """
    )
    public Mono<ResponseEntity<ResponseDTO<ScheduleResponseDTO>>> submitSchedule(
            @RequestBody ScheduleRequestDTO scheduleRequest) {
        log.info("📊 Отправка графика платежей для requestId: {}",
                scheduleRequest.getRequestId());

        return primeCordApiService.submitSchedule(scheduleRequest)
                .map(response -> {
                    if (response.getResult() == 1) {
                        log.info("✅ График успешно отправлен");
                        return ResponseEntity.ok(ResponseDTO.success(
                                response,
                                "График успешно отправлен"
                        ));
                    } else {
                        log.warn("⚠️ Ошибка при отправке графика: {}",
                                response.getResultDescription());
                        return ResponseEntity.badRequest().body(ResponseDTO.success(
                                response,
                                response.getResultDescription()
                        ));
                    }
                })
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ResponseDTO.error(null, "Ошибка при отправке графика: " + e.getMessage()))));
    }

    @GetMapping("/schedules/{requestId}/status")
    @Operation(
            summary = "Проверить статус коммерческого предложения",
            description = """
            Проверяет текущий статус отправленного коммерческого предложения.
            
            **Возможные статусы:**
            - `1` - график выбран клиентом (успех!)
            - `2` - график не выбран (клиент выбрал другое предложение)
            - `0` - график получен (в обработке у клиента)
            
            **Дополнительная информация (при status=1):**
            - Контактные данные покупателя для связи
            - Менеджер поставщика техники
            - Менеджер платформы PrimeCord
            - Ссылка на пакет документов
            
            **Использование:** Для отслеживания эффективности предложений.
            """
    )
    public Mono<ResponseEntity<ResponseDTO<ScheduleStatusResponseDTO>>> getScheduleStatus(
            @PathVariable String requestId) {
        log.info("📊 Запрос статуса графика для requestId: {}", requestId);

        return primeCordApiService.getScheduleStatus(requestId)
                .map(response -> ResponseEntity.ok(ResponseDTO.success(
                        response,
                        String.format("Статус графика: %d", response.getStatus() != null ? response.getStatus() : -1)
                )))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ResponseDTO.error(null, "Ошибка при получении статуса: " + e.getMessage()))));
    }
}