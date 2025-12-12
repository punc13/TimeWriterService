# Этап сборки с кешированием
FROM eclipse-temurin:21-jdk as builder

WORKDIR /app

# Копируем Gradle файлы отдельно для кеширования
COPY build.gradle.kts settings.gradle.kts gradlew ./
COPY gradle ./gradle

# Скачиваем зависимости (кешируется если build.gradle не менялся)
RUN ./gradlew dependencies --no-daemon

# Копируем исходный код
COPY src ./src

# Собираем JAR
RUN ./gradlew clean build -x test --no-daemon

# Финальный образ
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Копируем JAR
COPY --from=builder /app/build/libs/*.jar app.jar

# Безопасность: запускаем от непривилегированного пользователя
RUN addgroup --system spring && adduser --system --group spring
USER spring:spring

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]