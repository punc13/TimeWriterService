package com.leon.timeapp.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

@Configuration
public class FlywayConfig {

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Bean
    @Primary
    public Flyway postgresFlyway(@Qualifier("postgresDataSource") DataSource dataSource) {
        // 1. Сначала гарантируем создание базы
        createDatabaseIfNotExists();

        // 2. Затем настраиваем Flyway
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/postgres")
                .schemas("time_service")
                .createSchemas(true)  // ✅ ВАЖНО: разрешаем Flyway создавать схему
                .baselineOnMigrate(true)
                .baselineVersion("1")
                .validateOnMigrate(true)
                .load();

        // 3. Выполняем миграции
        try {
            flyway.migrate();
        } catch (Exception e) {
            System.err.println("Ошибка миграции: " + e.getMessage());
            // Если есть проблема с контрольными суммами
            flyway.repair();
            flyway.migrate();
        }

        return flyway;
    }

    private void createDatabaseIfNotExists() {
        System.out.println("=== Проверка базы данных ===");

        try {
            String baseUrl = datasourceUrl.replace("time_store", "postgres");
            System.out.println("Подключение к: " + baseUrl);

            Connection conn = DriverManager.getConnection(baseUrl, username, password);
            Statement stmt = conn.createStatement();

            boolean dbExists = stmt.executeQuery(
                    "SELECT 1 FROM pg_database WHERE datname = 'time_store'").next();

            if (!dbExists) {
                System.out.println("Создаю базу 'time_store'...");
                stmt.execute("CREATE DATABASE time_store");
                System.out.println("✅ База 'time_store' создана");
            } else {
                System.out.println("✅ База 'time_store' уже существует");
            }

            conn.close();

        } catch (Exception e) {
            System.err.println("❌ Ошибка при проверке базы: " + e.getMessage());
        }
    }

    // Flyway для H2
    @Bean
    public Flyway h2Flyway(@Qualifier("h2DataSource") DataSource dataSource) {
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/h2")
                .schemas("buffer")
                .createSchemas(true)  // ✅ Создавать схему если не существует
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .validateOnMigrate(true)
                .load();

        try {
            flyway.migrate();
        } catch (Exception e) {
            flyway.repair();
            flyway.migrate();
        }

        return flyway;
    }
}