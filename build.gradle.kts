plugins {
	java
	id("org.springframework.boot") version "3.3.4"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.leasinggateway"
version = "0.0.1-SNAPSHOT"
description = "API gateway for leasing system integration. Handles request transformation, business logic execution and provides administrative interface for lease management."

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies {
	// ===== ОСНОВНЫЕ ЗАВИСИМОСТИ =====

	// Бэкенд
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-mail")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-actuator")

	// WebClient для HTTP запросов
	implementation("org.springframework.boot:spring-boot-starter-webflux")

	// Фронтенд (админка)
	implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
	implementation("org.thymeleaf.extras:thymeleaf-extras-springsecurity6")

	// Документация API
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.6.0")

	implementation("org.apache.commons:commons-lang3:3.14.0")

	// JSON обработка
	implementation("com.fasterxml.jackson.core:jackson-databind:2.17.2")
	implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")

	// Миграции БД
	implementation("org.liquibase:liquibase-core")

	// Утилиты
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

	// База данных
	runtimeOnly("org.postgresql:postgresql")

	// Redis для кеширования
	implementation("org.springframework.boot:spring-boot-starter-data-redis-reactive")
	implementation("org.springframework.boot:spring-boot-starter-cache")
	implementation("io.lettuce:lettuce-core")

	// Для работы с JSON в Redis
	implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")

	// Утилиты
	implementation("org.apache.commons:commons-pool2:2.12.0")

	// ===== ТЕСТИРОВАНИЕ =====
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}