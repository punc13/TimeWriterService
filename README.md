# Leasing Gateway

Микросервис для автоматизации лизинговых расчетов и интеграции с платформой Праймкорд.

## 🎯 Назначение

Сервис выступает промежуточным звеном между платформой Праймкорд и внутренним калькулятором, обеспечивая:
- Автоматический прием заявок на расчет лизинга
- Преобразование данных между различными форматами API
- Управление статусами сделок через веб-интерфейс
- Отправку уведомлений менеджерам по email

## 🏗 Архитектура

```
External Systems      Leasing Gateway             Database & UI
┌─────────────┐      ┌─────────────────┐         ┌─────────────┐
│             │      │                 │         │             │
│  Праймкорд  │─────►│  LeasingGateway │────────►│ PostgreSQL  │
│             │ REST │                 │  JPA    │             │
└─────────────┘      └─────────────────┘         └─────────────┘
                              │
                              │ REST
                              ▼
                       ┌─────────────┐
                       │ Калькулятор │
                       │             │
                       └─────────────┘
                              │
                              │ Результат расчета
                              ▼            
                      ┌─────────────────┐           
                      │  LeasingGateway │           ┌─────────────┐ 
                      │ (сохр. результат│ ────────► │ Веб-админка │ Админка (Thymeleaf) читает заявки и статусы 
                      │  в БД)          │           └─────────────┘           
                      └─────────────────┘                        
                              │
                              │ Результат расчета
                              ▼
                       ┌─────────────┐
                       │             │
                       │  Праймкорд  │
                       │             │
                       └─────────────┘
```



## 🛠 Технологический стек

### Backend
- Java 21 + Spring Boot 3.3.4
- Spring Web – REST API
- Spring WebFlux – WebClient для асинхронных HTTP-запросов
- Spring Data JPA + PostgreSQL – работа с базой данных
- Spring Security – аутентификация и авторизация
- Spring Mail – отправка email уведомлений
- Spring Validation – проверка данных на уровне DTO и сущностей
- Spring Actuator – метрики и health-check эндпоинты
- Liquibase – управление миграциями базы данных
- Jackson – сериализация/десериализация JSON, поддержка Java 8+ дат/времени
- Apache Commons Lang – утилиты для работы со строками, коллекциями и объектами
- Lombok – генерация boilerplate кода (геттеры, сеттеры, конструкторы)

### Frontend
- Thymeleaf – серверный рендеринг HTML
- Thymeleaf Extras Spring Security – интеграция с авторизацией Spring Security для шаблонов
- Bootstrap – оформление административной панели

### Документация API
- SpringDoc OpenAPI – автоматическая генерация Swagger UI документации

### Инфраструктура и сборка
- Docker + Docker Compose – контейнеризация сервисов
- Gradle Kotlin DSL – система сборки и управления зависимостями

## 🚀 Быстрый старт

```bash
# Клонирование репозитория
git clone https://github.com/your-username/leasing-gateway.git
cd leasing-gateway

# Запуск в Docker
docker-compose up -d
Приложение будет доступно по адресу: http://localhost:8080

📚 Документация
Swagger UI: http://localhost:8080/swagger-ui.html

Админ-панель: http://localhost:8080/admin

Health check: http://localhost:8080/actuator/health

🔧 Разработка
bash
# Сборка проекта
./gradlew clean build

# Запуск без Docker
./gradlew bootRun
📝 API Endpoints
POST /api/calculate - расчет лизингового платежа

GET /api/applications - список заявок

PUT /api/applications/{id}/status - обновление статуса заявки